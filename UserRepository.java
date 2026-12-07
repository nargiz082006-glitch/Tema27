package restaurant;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UserRepository {

    // CREATE
    public Customer createCustomer(String username, String password, String fullName, String phone)
            throws RestaurantException {
        String sql = "INSERT INTO users (username, password, full_name, role, phone) VALUES (?, ?, ?, 'CUSTOMER', ?) RETURNING id";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, username.trim());
            stmt.setString(2, password);
            stmt.setString(3, fullName.trim());
            stmt.setString(4, phone == null ? "" : phone.trim());

            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                String id = "U-" + rs.getInt("id");
                return new Customer(id, username.trim(), password, fullName.trim(), phone == null ? "" : phone.trim());
            }
            throw new RestaurantException("Не удалось создать пользователя.");
        } catch (SQLException e) {
            if ("23505".equals(e.getSQLState())) {
                throw new RestaurantException("Пользователь с логином '" + username + "' уже существует.");
            }
            throw new RestaurantException("Ошибка при сохранении пользователя: " + e.getMessage());
        }
    }

    // READ (по логину)
    public User findByUsername(String username) throws RestaurantException {
        String sql = "SELECT id, username, password, full_name, role, phone FROM users WHERE LOWER(username) = LOWER(?)";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, username.trim());
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return mapUser(rs);
            }
            return null;
        } catch (SQLException e) {
            throw new RestaurantException("Ошибка поиска пользователя: " + e.getMessage());
        }
    }

    // READ (все пользователи)
    public List<User> findAll() throws RestaurantException {
        List<User> list = new ArrayList<>();
        String sql = "SELECT id, username, password, full_name, role, phone FROM users ORDER BY id";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(mapUser(rs));
            }
            return list;
        } catch (SQLException e) {
            throw new RestaurantException("Ошибка чтения пользователей: " + e.getMessage());
        }
    }

    // UPDATE
    public void updateFullName(String username, String newFullName) throws RestaurantException {
        String sql = "UPDATE users SET full_name = ? WHERE LOWER(username) = LOWER(?)";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, newFullName.trim());
            stmt.setString(2, username.trim());
            if (stmt.executeUpdate() == 0) {
                throw new RestaurantException("Пользователь '" + username + "' не найден.");
            }
        } catch (SQLException e) {
            throw new RestaurantException("Ошибка обновления пользователя: " + e.getMessage());
        }
    }

    // DELETE
    public void deleteByUsername(String username) throws RestaurantException {
        String sql = "DELETE FROM users WHERE LOWER(username) = LOWER(?)";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, username.trim());
            if (stmt.executeUpdate() == 0) {
                throw new RestaurantException("Пользователь '" + username + "' не найден.");
            }
        } catch (SQLException e) {
            throw new RestaurantException("Ошибка удаления пользователя: " + e.getMessage());
        }
    }

    private User mapUser(ResultSet rs) throws SQLException {
        String id = "U-" + rs.getInt("id");
        String username = rs.getString("username");
        String password = rs.getString("password");
        String fullName = rs.getString("full_name");
        String role = rs.getString("role");
        String phone = rs.getString("phone");

        if ("WAITER".equalsIgnoreCase(role)) {
            return new Waiter(id, username, password, fullName);
        }
        return new Customer(id, username, password, fullName, phone);
    }
}