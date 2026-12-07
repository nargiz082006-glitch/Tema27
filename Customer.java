package restaurant;

public class Customer extends User {
    private String phone;

    public Customer(String id, String username, String password, String fullName, String phone) {
        super(id, username, password, fullName);
        this.phone = phone;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    @Override
    public String getRoleName() {
        return "Гость";
    }
}