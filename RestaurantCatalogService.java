package restaurant;

import java.util.*;

public class RestaurantCatalogService {
    private final Map<String, MenuItem> menuById = new HashMap<>();
    private final Set<String> registeredItemNames = new HashSet<>();
    private final List<Order> activeOrders = new ArrayList<>();
    private final MenuItemFactory factory = new MenuItemFactory();

    public RestaurantCatalogService() {
        seedDefaultMenu();
    }

    private void seedDefaultMenu() {
        try {
            addMenuItem(factory.createDish("M-1", "Лагман по-уйгурски", 2400.0, true, 20, false));
            addMenuItem(factory.createDish("M-2", "Салат Цезарь", 1950.0, true, 10, false));
            addMenuItem(factory.createDish("M-3", "Овощи гриль", 1600.0, true, 15, true));
            addMenuItem(factory.createBeverage("M-4", "Морс клюквенный", 750.0, true, 300, true));
            addMenuItem(factory.createBeverage("M-5", "Чай зелёный с мятой", 850.0, true, 500, false));
        } catch (RestaurantException e) {
            throw new IllegalStateException("Ошибка заполнения стартового меню: " + e.getMessage(), e);
        }
    }

    public void addMenuItem(MenuItem item) {
        menuById.put(item.getId(), item);
        registeredItemNames.add(item.getName().toLowerCase(Locale.ROOT));
    }

    public MenuItem findMenuItemById(String id) {
        return menuById.get(id);
    }

    public List<MenuItem> getAllMenuItems() {
        List<MenuItem> result = new ArrayList<>();
        for (Map.Entry<String, MenuItem> entry : menuById.entrySet()) {
            result.add(entry.getValue());
        }
        return result;
    }

    public boolean isItemNameTaken(String name) {
        return registeredItemNames.contains(name.trim().toLowerCase(Locale.ROOT));
    }

    public void addActiveOrder(Order order) {
        activeOrders.add(order);
    }

    public List<Order> getActiveOrdersSnapshot() {
        List<Order> copy = new ArrayList<>();
        for (int i = 0; i < activeOrders.size(); i++) {
            copy.add(activeOrders.get(i));
        }
        return copy;
    }

    public int removeFinishedOrdersUsingIterator() {
        int removedCount = 0;
        Iterator<Order> iterator = activeOrders.iterator();
        while (iterator.hasNext()) {
            Order order = iterator.next();
            if (order.getStatus() == Order.Status.PAID || order.getStatus() == Order.Status.CANCELLED) {
                iterator.remove();
                removedCount++;
            }
        }
        return removedCount;
    }
}