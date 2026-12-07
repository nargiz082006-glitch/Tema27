package restaurant;

public class CashPaymentStrategy implements PaymentStrategy {

    @Override
    public String getMethodName() {
        return "Наличные";
    }

    @Override
    public String processPayment(Order order) throws RestaurantException {
        if (order == null || order.getTotalAmount() <= 0) {
            throw new RestaurantException("Некорректная сумма заказа для оплаты наличными.");
        }
        return String.format("Приняты наличные на сумму %.2f тг по заказу %s.",
                order.getTotalAmount(), order.getOrderId());
    }
}