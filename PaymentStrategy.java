package restaurant;

public interface PaymentStrategy {
    String getMethodName();
    String processPayment(Order order) throws RestaurantException;
}