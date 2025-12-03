package model;

public class User {
    private int userId;      // 4-digit
    private String password; // 8 chars
    private Role role;

    public User(int userId, String password, Role role) {
        this.userId = userId;
        this.password = password;
        this.role = role;
    }

    public int getUserId() {
        return userId;
    }

    public String getPassword() {
        return password;
    }

    public Role getRole() {
        return role;
    }
}
