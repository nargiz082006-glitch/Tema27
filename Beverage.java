package restaurant;

public class Beverage extends MenuItem {
    private final int volumeMl;
    private final boolean cold;

    public Beverage(String id, String name, double price, boolean available, int volumeMl, boolean cold)
            throws RestaurantException {
        super(id, name, price, available);
        this.volumeMl = volumeMl;
        this.cold = cold;
    }

    public int getVolumeMl() {
        return volumeMl;
    }

    public boolean isCold() {
        return cold;
    }

    @Override
    public String getPreparationInfo() {
        return "Напиток, " + volumeMl + " мл (" + (cold ? "холодный" : "горячий") + ")";
    }
}