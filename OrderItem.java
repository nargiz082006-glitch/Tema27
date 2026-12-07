package restaurant;

public class OrderItem {
    private final String itemName;
    private final double unitPrice;
    private final int quantity;

    public OrderItem(String itemName, double unitPrice, int quantity) throws RestaurantException {
        if (quantity <= 0) {
            throw new RestaurantException("Количество должно быть больше нуля.");
        }
        this.itemName = itemName;
        this.unitPrice = unitPrice;
        this.quantity = quantity;
    }

    public double getSubtotal() {
        return unitPrice * quantity;
    }

    @Override
    public String toString() {
        return String.format("  • %s x%d — %.2f тг", itemName, quantity, getSubtotal());
    }
}