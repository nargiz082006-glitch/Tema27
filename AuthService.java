package restaurant;

import java.util.ArrayList;
import java.util.List;

public class AuthService {
    private final List<User> users = new ArrayList<>();
    private int nextId = 1;

    public AuthService() {
        // Стартовые аккаунты для проверки входа
        users.add(new Waiter("U-" + (nextId++), "waiter1", "1234", "Алия Нурланова"));
        users.add(new Customer("U-" + (nextId++), "guest1", "1234", "Тимур Сериков", "+7-701-555-0199"));
    }

    public Customer registerCustomer(String username, String password, String fullName, String phone)
            throws RestaurantException {
        if (username == null || username.isBlank() || password == null || password.isBlank()) {
            throw new RestaurantException("Логин и пароль не могут быть пустыми.");
        }
        if (fullName == null || fullName.isBlank()) {
            throw new RestaurantException("Имя пользователя не может быть пустым.");
        }
        for (User u : users) {
            if (u.getUsername().equalsIgnoreCase(username.trim())) {
                throw new RestaurantException("Пользователь с логином '" + username + "' уже существует.");
            }
        }
        Customer customer = new Customer("U-" + (nextId++), username.trim(), password, fullName.trim(), phone.trim());
        users.add(customer);
        return customer;
    }

    public User login(String username, String password) throws RestaurantException {
        if (username == null || password == null) {
            throw new RestaurantException("Введите логин и пароль.");
        }
        for (User u : users) {
            if (u.getUsername().equalsIgnoreCase(username.trim())) {
                if (!u.checkPassword(password)) {
                    throw new RestaurantException("Неверный пароль.");
                }
                return u;
            }
        }
        throw new RestaurantException("Пользователь с логином '" + username + "' не найден.");
    }

    public Waiter findAnyWaiter() throws RestaurantException {
        for (User u : users) {
            if (u instanceof Waiter waiter) {
                return waiter;
            }
        }
        throw new RestaurantException("В системе нет доступных официантов.");
    }
}