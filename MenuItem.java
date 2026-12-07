package restaurant;

public abstract class MenuItem {
    private final String id;
    private final String name;
    private final double price;
    private boolean available;

    public MenuItem(String id, String name, double price, boolean available) throws RestaurantException {
        if (price <= 0) {
            throw new RestaurantException("Цена позиции меню должна быть больше нуля.");
        }
        this.id = id;
        this.name = name;
        this.price = price;
        this.available = available;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public double getPrice() {
        return price;
    }

    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }

    public abstract String getPreparationInfo();

    @Override
    public String toString() {
        String status = available ? "Доступно" : "Нет в наличии";
        return String.format("[%s] %s — %.2f тг (%s) | %s", id, name, price, status, getPreparationInfo());
    }
}