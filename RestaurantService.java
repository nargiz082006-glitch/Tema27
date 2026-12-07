package restaurant;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class RestaurantService {
    private final List<MenuItem> menu = new ArrayList<>();
    private final List<Table> tables = new ArrayList<>();
    private final List<Order> orders = new ArrayList<>();
    private int orderCounter = 1;
    private int receiptCounter = 1;

    public RestaurantService() throws RestaurantException {
        menu.add(new Dish("M-1", "Лагман по-уйгурски", 2400.0, true, 20, false));
        menu.add(new Dish("M-2", "Салат Цезарь", 1950.0, true, 10, false));
        menu.add(new Dish("M-3", "Овощи гриль", 1600.0, true, 15, true));
        menu.add(new Beverage("M-4", "Морс клюквенный", 750.0, true, 300, true));
        menu.add(new Beverage("M-5", "Чай зелёный с мятой", 850.0, true, 500, false));

        tables.add(new Table(1, 2));
        tables.add(new Table(2, 4));
        tables.add(new Table(3, 6));
    }

    public List<MenuItem> getMenu() {
        return menu;
    }

    public List<Table> getTables() {
        return tables;
    }

    public MenuItem findMenuItemById(String id) throws RestaurantException {
        for (MenuItem item : menu) {
            if (item.getId().equalsIgnoreCase(id.trim())) {
                return item;
            }
        }
        throw new RestaurantException("Позиция меню с кодом '" + id + "' не найдена.");
    }

    public Table findTableByNumber(int tableNumber) throws RestaurantException {
        for (Table table : tables) {
            if (table.getNumber() == tableNumber) {
                return table;
            }
        }
        throw new RestaurantException("Стол №" + tableNumber + " не существует.");
    }

    public Order createOrder(User currentUser, Waiter waiter, int tableNumber, Map<String, Integer> itemQuantities)
            throws RestaurantException {
        if (itemQuantities == null || itemQuantities.isEmpty()) {
            throw new RestaurantException("Заказ должен содержать хотя бы одну позицию.");
        }
        Table table = findTableByNumber(tableNumber);
        if (table.isOccupied()) {
            throw new RestaurantException("Стол №" + tableNumber + " уже занят.");
        }

        Order order = new Order("ORD-" + (orderCounter++), currentUser, waiter, table);
        for (Map.Entry<String, Integer> entry : itemQuantities.entrySet()) {
            MenuItem menuItem = findMenuItemById(entry.getKey());
            order.addItem(menuItem, entry.getValue());
        }

        table.setOccupied(true);
        waiter.incrementTablesServed();
        orders.add(order);
        return order;
    }

    public PaymentReceipt payOrder(String orderId, String paymentMethod) throws RestaurantException {
        Order order = findOrderById(orderId);
        if (order.getStatus() != Order.Status.CREATED) {
            throw new RestaurantException("Заказ нельзя оплатить (текущий статус: " + order.getStatus().getLabel() + ").");
        }
        if (paymentMethod == null || paymentMethod.isBlank()) {
            throw new RestaurantException("Укажите способ оплаты (Наличные / Карта).");
        }
        order.setStatus(Order.Status.PAID);
        order.getTable().setOccupied(false);
        return new PaymentReceipt("RCP-" + (receiptCounter++), order, paymentMethod.trim(), order.getTotalAmount());
    }

    public void cancelOrder(String orderId) throws RestaurantException {
        Order order = findOrderById(orderId);
        if (order.getStatus() != Order.Status.CREATED) {
            throw new RestaurantException("Отменить можно только активный заказ (статус: Создан).");
        }
        order.setStatus(Order.Status.CANCELLED);
        order.getTable().setOccupied(false);
    }

    public List<Order> getOrdersForUser(User user) {
        List<Order> result = new ArrayList<>();
        for (Order o : orders) {
            if (o.getCustomer().getId().equals(user.getId()) || user instanceof Waiter) {
                result.add(o);
            }
        }
        return result;
    }

    private Order findOrderById(String orderId) throws RestaurantException {
        for (Order o : orders) {
            if (o.getOrderId().equalsIgnoreCase(orderId.trim())) {
                return o;
            }
        }
        throw new RestaurantException("Заказ '" + orderId + "' не найден.");
    }
}