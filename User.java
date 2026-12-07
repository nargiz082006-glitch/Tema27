package restaurant;

public abstract class User {
    private final String id;
    private final String username;
    private String password;
    private String fullName;

    public User(String id, String username, String password, String fullName) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.fullName = fullName;
    }

    public String getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public boolean checkPassword(String candidate) {
        return this.password.equals(candidate);
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public abstract String getRoleName();

    @Override
    public String toString() {
        return String.format("[%s] %s (@%s)", getRoleName(), fullName, username);
    }
}