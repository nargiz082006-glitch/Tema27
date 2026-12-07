package restaurant;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class OrderRepository {

    // CREATE
    public int saveOrder(Order order, int dbCustomerId, int dbWaiterId) throws RestaurantException {
        String insertOrderSql = """
                INSERT INTO orders (order_code, customer_id, waiter_id, table_number, status, total_amount)
                VALUES (?, ?, ?, ?, ?, ?) RETURNING id
                """;
        String insertItemSql = """
                INSERT INTO order_items (order_id, item_name, unit_price, quantity)
                VALUES (?, ?, ?, ?)
                """;
        String updateTableSql = "UPDATE restaurant_tables SET occupied = TRUE WHERE table_number = ?";

        try (Connection conn = DatabaseConnection.getInstance().getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement orderStmt = conn.prepareStatement(insertOrderSql);
                 PreparedStatement itemStmt = conn.prepareStatement(insertItemSql);
                 PreparedStatement tableStmt = conn.prepareStatement(updateTableSql)) {

                orderStmt.setString(1, order.getOrderId());
                orderStmt.setInt(2, dbCustomerId);
                orderStmt.setInt(3, dbWaiterId);
                orderStmt.setInt(4, order.getTable().getNumber());
                orderStmt.setString(5, order.getStatus().name());
                orderStmt.setDouble(6, order.getTotalAmount());

                ResultSet rs = orderStmt.executeQuery();
                if (!rs.next()) {
                    throw new RestaurantException("Не удалось получить ID заказа.");
                }
                int dbOrderId = rs.getInt("id");

                for (OrderItem item : order.getItems()) {
                    int qty = getQuantityFromItem(item);
                    double unitPrice = qty > 0 ? item.getSubtotal() / qty : item.getSubtotal();
                    itemStmt.setInt(1, dbOrderId);
                    itemStmt.setString(2, item.toString());
                    itemStmt.setDouble(3, unitPrice);
                    itemStmt.setInt(4, qty);
                    itemStmt.addBatch();
                }
                itemStmt.executeBatch();

                tableStmt.setInt(1, order.getTable().getNumber());
                tableStmt.executeUpdate();

                conn.commit();
                return dbOrderId;
            } catch (Exception ex) {
                conn.rollback();
                throw new RestaurantException("Ошибка сохранения заказа (транзакция отменена): " + ex.getMessage());
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            throw new RestaurantException("Ошибка работы с БД при создании заказа: " + e.getMessage());
        }
    }

    // READ (история заказов)
    public List<String> findOrderSummariesByUsername(String username, boolean isWaiter) throws RestaurantException {
        List<String> summaries = new ArrayList<>();
        String sql = isWaiter
                ? """
                  SELECT o.order_code, o.table_number, o.status, o.total_amount, o.created_at, u.full_name AS guest_name
                  FROM orders o
                  JOIN users u ON o.customer_id = u.id
                  ORDER BY o.id DESC
                  """
                : """
                  SELECT o.order_code, o.table_number, o.status, o.total_amount, o.created_at, u.full_name AS guest_name
                  FROM orders o
                  JOIN users u ON o.customer_id = u.id
                  WHERE LOWER(u.username) = LOWER(?)
                  ORDER BY o.id DESC
                  """;

        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            if (!isWaiter) {
                stmt.setString(1, username.trim());
            }
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                String line = String.format("Заказ %s | Стол №%d | Гость: %s | Статус: %s | Итого: %.2f тг | %s",
                        rs.getString("order_code"),
                        rs.getInt("table_number"),
                        rs.getString("guest_name"),
                        rs.getString("status"),
                        rs.getDouble("total_amount"),
                        rs.getTimestamp("created_at").toLocalDateTime().toLocalDate());
                summaries.add(line);
            }
            return summaries;
        } catch (SQLException e) {
            throw new RestaurantException("Ошибка чтения истории заказов: " + e.getMessage());
        }
    }

    // UPDATE (обновление статуса заказа и освобождение стола)
    public void updateOrderStatus(String orderCode, Order.Status newStatus) throws RestaurantException {
        String selectSql = "SELECT table_number FROM orders WHERE LOWER(order_code) = LOWER(?)";
        String updateOrderSql = "UPDATE orders SET status = ? WHERE LOWER(order_code) = LOWER(?)";
        String freeTableSql = "UPDATE restaurant_tables SET occupied = FALSE WHERE table_number = ?";

        try (Connection conn = DatabaseConnection.getInstance().getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement selStmt = conn.prepareStatement(selectSql);
                 PreparedStatement updStmt = conn.prepareStatement(updateOrderSql);
                 PreparedStatement tblStmt = conn.prepareStatement(freeTableSql)) {

                selStmt.setString(1, orderCode.trim());
                ResultSet rs = selStmt.executeQuery();
                if (!rs.next()) {
                    throw new RestaurantException("Заказ '" + orderCode + "' не найден в БД.");
                }
                int tableNumber = rs.getInt("table_number");

                updStmt.setString(1, newStatus.name());
                updStmt.setString(2, orderCode.trim());
                updStmt.executeUpdate();

                if (newStatus == Order.Status.PAID || newStatus == Order.Status.CANCELLED) {
                    tblStmt.setInt(1, tableNumber);
                    tblStmt.executeUpdate();
                }

                conn.commit();
            } catch (Exception ex) {
                conn.rollback();
                throw new RestaurantException("Ошибка обновления заказа: " + ex.getMessage());
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            throw new RestaurantException("Ошибка БД при обновлении заказа: " + e.getMessage());
        }
    }

    // DELETE (удаление заказа из БД)
    public void deleteOrderByCode(String orderCode) throws RestaurantException {
        String sql = "DELETE FROM orders WHERE LOWER(order_code) = LOWER(?)";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, orderCode.trim());
            if (stmt.executeUpdate() == 0) {
                throw new RestaurantException("Заказ '" + orderCode + "' не найден для удаления.");
            }
        } catch (SQLException e) {
            throw new RestaurantException("Ошибка удаления заказа из БД: " + e.getMessage());
        }
    }

    private int getQuantityFromItem(OrderItem item) {
        String text = item.toString();
        int xIndex = text.lastIndexOf(" x");
        int dashIndex = text.lastIndexOf(" — ");
        if (xIndex != -1 && dashIndex != -1 && dashIndex > xIndex + 2) {
            try {
                return Integer.parseInt(text.substring(xIndex + 2, dashIndex).trim());
            } catch (NumberFormatException ignored) {
            }
        }
        return 1;
    }
}