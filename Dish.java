package restaurant;

public class Dish extends MenuItem {
    private final int prepMinutes;
    private final boolean vegetarian;

    public Dish(String id, String name, double price, boolean available, int prepMinutes, boolean vegetarian)
            throws RestaurantException {
        super(id, name, price, available);
        this.prepMinutes = prepMinutes;
        this.vegetarian = vegetarian;
    }

    public int getPrepMinutes() {
        return prepMinutes;
    }

    public boolean isVegetarian() {
        return vegetarian;
    }

    @Override
    public String getPreparationInfo() {
        return "Блюдо, готовка ~" + prepMinutes + " мин" + (vegetarian ? ", вегетарианское" : "");
    }
}