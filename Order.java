package restaurant;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Order {
    public enum Status {
        CREATED("Создан"),
        PAID("Оплачен"),
        CANCELLED("Отменён");

        private final String label;

        Status(String label) {
            this.label = label;
        }

        public String getLabel() {
            return label;
        }
    }

    private final String orderId;
    private final User customer;
    private final Waiter waiter;
    private final Table table;
    private final List<OrderItem> items = new ArrayList<>();
    private final LocalDateTime createdAt;
    private Status status;

    public Order(String orderId, User customer, Waiter waiter, Table table) {
        this.orderId = orderId;
        this.customer = customer;
        this.waiter = waiter;
        this.table = table;
        this.createdAt = LocalDateTime.now();
        this.status = Status.CREATED;
    }

    public String getOrderId() {
        return orderId;
    }

    public User getCustomer() {
        return customer;
    }

    public Waiter getWaiter() {
        return waiter;
    }

    public Table getTable() {
        return table;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    public void addItem(MenuItem menuItem, int quantity) throws RestaurantException {
        if (status != Status.CREATED) {
            throw new RestaurantException("Нельзя изменять заказ со статусом: " + status.getLabel());
        }
        if (!menuItem.isAvailable()) {
            throw new RestaurantException("Позиция '" + menuItem.getName() + "' сейчас недоступна.");
        }
        items.add(new OrderItem(menuItem.getName(), menuItem.getPrice(), quantity));
    }

    public List<OrderItem> getItems() {
        return Collections.unmodifiableList(items);
    }

    public double getTotalAmount() {
        double sum = 0;
        for (OrderItem item : items) {
            sum += item.getSubtotal();
        }
        return sum;
    }

    @Override
    public String toString() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("Заказ %s | Стол №%d | Официант: %s | Статус: %s | Итого: %.2f тг (%s)\n",
                orderId, table.getNumber(), waiter.getFullName(), status.getLabel(), getTotalAmount(), createdAt.format(fmt)));
        for (OrderItem item : items) {
            sb.append(item.toString()).append("\n");
        }
        return sb.toString().trim();
    }
}