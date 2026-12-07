package restaurant;

public class Table {
    private final int number;
    private final int seats;
    private boolean occupied;

    public Table(int number, int seats) throws RestaurantException {
        if (seats <= 0) {
            throw new RestaurantException("Количество мест за столом должно быть больше 0.");
        }
        this.number = number;
        this.seats = seats;
        this.occupied = false;
    }

    public int getNumber() {
        return number;
    }

    public int getSeats() {
        return seats;
    }

    public boolean isOccupied() {
        return occupied;
    }

    public void setOccupied(boolean occupied) {
        this.occupied = occupied;
    }

    @Override
    public String toString() {
        return String.format("Стол №%d (мест: %d) — %s", number, seats, occupied ? "Занят" : "Свободен");
    }
}