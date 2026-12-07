package restaurant;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        AuthService authService = new AuthService();
        RestaurantService restaurantService;

        try {
            restaurantService = new RestaurantService();
        } catch (RestaurantException e) {
            System.out.println("Ошибка инициализации системы: " + e.getMessage());
            return;
        }

        boolean appRunning = true;
        while (appRunning) {
            User currentUser = authScreen(scanner, authService);
            if (currentUser == null) {
                appRunning = false;
                break;
            }
            mainMenuLoop(scanner, authService, restaurantService, currentUser);
        }

        System.out.println("Работа программы завершена. До свидания!");
        scanner.close();
    }

    private static User authScreen(Scanner scanner, AuthService authService) {
        while (true) {
            System.out.println("\n=== СИСТЕМА РЕСТОРАНА — ВХОД ===");
            System.out.println("1. Регистрация нового гостя");
            System.out.println("2. Авторизация");
            System.out.println("0. Выход из программы");
            System.out.print("Выберите действие: ");

            String choice = scanner.nextLine().trim();
            try {
                switch (choice) {
                    case "1" -> {
                        System.out.print("Логин: ");
                        String username = scanner.nextLine();
                        System.out.print("Пароль: ");
                        String password = scanner.nextLine();
                        System.out.print("Имя и фамилия: ");
                        String fullName = scanner.nextLine();
                        System.out.print("Телефон: ");
                        String phone = scanner.nextLine();
                        Customer registered = authService.registerCustomer(username, password, fullName, phone);
                        System.out.println("Регистрация успешна! Вы вошли как: " + registered);
                        return registered;
                    }
                    case "2" -> {
                        System.out.print("Логин: ");
                        String username = scanner.nextLine();
                        System.out.print("Пароль: ");
                        String password = scanner.nextLine();
                        User user = authService.login(username, password);
                        System.out.println("Добро пожаловать, " + user + "!");
                        return user;
                    }
                    case "0" -> {
                        return null;
                    }
                    default -> System.out.println("Неверный пункт меню. Попробуйте снова.");
                }
            } catch (RestaurantException e) {
                System.out.println("Ошибка: " + e.getMessage());
            }
        }
    }

    private static void mainMenuLoop(Scanner scanner, AuthService authService,
                                     RestaurantService restaurantService, User currentUser) {
        boolean loggedIn = true;
        while (loggedIn) {
            System.out.println("\n=== ГЛАВНОЕ МЕНЮ (" + currentUser.getFullName() + ") ===");
            System.out.println("1. Показать меню");
            System.out.println("2. Показать столы");
            System.out.println("3. Создать заказ");
            System.out.println("4. Оплатить заказ");
            System.out.println("5. Отменить заказ");
            System.out.println("6. История заказов");
            System.out.println("7. Выйти из аккаунта");
            System.out.print("Выберите пункт: ");

            String choice = scanner.nextLine().trim();
            try {
                switch (choice) {
                    case "1" -> printMenu(restaurantService.getMenu());
                    case "2" -> printTables(restaurantService.getTables());
                    case "3" -> handleCreateOrder(scanner, authService, restaurantService, currentUser);
                    case "4" -> handlePayOrder(scanner, restaurantService);
                    case "5" -> handleCancelOrder(scanner, restaurantService);
                    case "6" -> handleHistory(restaurantService, currentUser);
                    case "7" -> {
                        System.out.println("Выход из аккаунта...");
                        loggedIn = false;
                    }
                    default -> System.out.println("Неизвестная команда.");
                }
            } catch (RestaurantException e) {
                System.out.println("Ошибка операции: " + e.getMessage());
            } catch (NumberFormatException e) {
                System.out.println("Ошибка ввода числа: введите корректное целое значение.");
            }
        }
    }

    private static void printMenu(List<MenuItem> menu) {
        System.out.println("\n--- МЕНЮ РЕСТОРАНА ---");
        for (MenuItem item : menu) {
            System.out.println(item);
        }
    }

    private static void printTables(List<Table> tables) {
        System.out.println("\n--- СТОЛЫ ---");
        for (Table t : tables) {
            System.out.println(t);
        }
    }

    private static void handleCreateOrder(Scanner scanner, AuthService authService,
                                          RestaurantService restaurantService, User currentUser)
            throws RestaurantException {
        printMenu(restaurantService.getMenu());
        printTables(restaurantService.getTables());

        System.out.print("Введите номер стола: ");
        int tableNumber = Integer.parseInt(scanner.nextLine().trim());

        Map<String, Integer> items = new LinkedHashMap<>();
        while (true) {
            System.out.print("Введите код блюда/напитка (например, M-1) или 'done' для завершения: ");
            String code = scanner.nextLine().trim();
            if (code.equalsIgnoreCase("done")) {
                break;
            }
            System.out.print("Количество: ");
            int qty = Integer.parseInt(scanner.nextLine().trim());
            items.merge(code, qty, Integer::sum);
        }

        Waiter waiter = authService.findAnyWaiter();
        Order order = restaurantService.createOrder(currentUser, waiter, tableNumber, items);
        System.out.println("Заказ успешно создан:\n" + order);
    }

    private static void handlePayOrder(Scanner scanner, RestaurantService restaurantService)
            throws RestaurantException {
        System.out.print("Введите номер заказа (например, ORD-1): ");
        String orderId = scanner.nextLine().trim();
        System.out.print("Способ оплаты (Карта / Наличные): ");
        String method = scanner.nextLine().trim();

        PaymentReceipt receipt = restaurantService.payOrder(orderId, method);
        System.out.println("Оплата прошла успешно! " + receipt);
    }

    private static void handleCancelOrder(Scanner scanner, RestaurantService restaurantService)
            throws RestaurantException {
        System.out.print("Введите номер заказа для отмены (например, ORD-1): ");
        String orderId = scanner.nextLine().trim();
        restaurantService.cancelOrder(orderId);
        System.out.println("Заказ " + orderId + " отменён, стол освобождён.");
    }

    private static void handleHistory(RestaurantService restaurantService, User currentUser) {
        List<Order> userOrders = restaurantService.getOrdersForUser(currentUser);
        System.out.println("\n--- ИСТОРИЯ ЗАКАЗОВ ---");
        if (userOrders.isEmpty()) {
            System.out.println("Заказов пока нет.");
            return;
        }
        for (Order o : userOrders) {
            System.out.println(o);
            System.out.println("------------------------");
        }
    }
}