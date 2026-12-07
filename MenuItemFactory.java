package restaurant;

public class MenuItemFactory {

    public MenuItem createDish(String id, String name, double price, boolean available,
                               int prepMinutes, boolean vegetarian) throws RestaurantException {
        return new Dish(id, name, price, available, prepMinutes, vegetarian);
    }

    public MenuItem createBeverage(String id, String name, double price, boolean available,
                                   int volumeMl, boolean cold) throws RestaurantException {
        return new Beverage(id, name, price, available, volumeMl, cold);
    }
}