package restaurant;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class PaymentReceipt {
    private final String receiptId;
    private final Order order;
    private final String method;
    private final double amount;
    private final LocalDateTime paidAt;

    public PaymentReceipt(String receiptId, Order order, String method, double amount) {
        this.receiptId = receiptId;
        this.order = order;
        this.method = method;
        this.amount = amount;
        this.paidAt = LocalDateTime.now();
    }

    @Override
    public String toString() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");
        return String.format("Чек %s | Заказ %s | Оплата: %s | Сумма: %.2f тг | %s",
                receiptId, order.getOrderId(), method, amount, paidAt.format(fmt));
    }
}