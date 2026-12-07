package restaurant;

public class Waiter extends User {
    private int tablesServed;

    public Waiter(String id, String username, String password, String fullName) {
        super(id, username, password, fullName);
        this.tablesServed = 0;
    }

    public int getTablesServed() {
        return tablesServed;
    }

    public void incrementTablesServed() {
        this.tablesServed++;
    }

    @Override
    public String getRoleName() {
        return "Официант";
    }
}