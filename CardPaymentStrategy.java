package restaurant;

public class CardPaymentStrategy implements PaymentStrategy {
    private final String maskedCard;

    public CardPaymentStrategy(String maskedCard) {
        this.maskedCard = maskedCard;
    }

    @Override
    public String getMethodName() {
        return "Карта (" + maskedCard + ")";
    }

    @Override
    public String processPayment(Order order) throws RestaurantException {
        if (order == null || order.getTotalAmount() <= 0) {
            throw new RestaurantException("Некорректная сумма заказа для оплаты картой.");
        }
        return String.format("Оплачено картой %s на сумму %.2f тг по заказу %s.",
                maskedCard, order.getTotalAmount(), order.getOrderId());
    }
}