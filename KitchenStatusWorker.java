package restaurant;

import java.util.List;
import java.util.function.Consumer;

public class KitchenStatusWorker implements Runnable {
    private final RestaurantCatalogService catalogService;
    private final Consumer<String> onLogMessage;
    private volatile boolean running = true;

    public KitchenStatusWorker(RestaurantCatalogService catalogService, Consumer<String> onLogMessage) {
        this.catalogService = catalogService;
        this.onLogMessage = onLogMessage;
    }

    public void stopWorker() {
        running = false;
    }

    @Override
    public void run() {
        while (running) {
            try {
                Thread.sleep(5000);
                if (!running) {
                    break;
                }
                List<Order> orders = catalogService.getActiveOrdersSnapshot();
                if (!orders.isEmpty()) {
                    for (Order order : orders) {
                        if (order.getStatus() == Order.Status.CREATED) {
                            String msg = "[Кухня] Заказ " + order.getOrderId()
                                    + " (стол №" + order.getTable().getNumber() + ") готовится...";
                            if (onLogMessage != null) {
                                onLogMessage.accept(msg);
                            }
                        }
                    }
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }
}