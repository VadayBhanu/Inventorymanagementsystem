package service;

import java.util.ArrayList;
import java.util.List;
import model.Role;
import model.User;

public class AuthService {
    private List<User> users = new ArrayList<>();

    public AuthService() {
        // hardcoded demo users
        users.add(new User(1001, "admin123", Role.ADMIN)); // 4-digit, 8-char
        users.add(new User(2001, "cashier1", Role.POS));
    }

    public User login(int userId, String password) {
        String pwd = password == null ? "" : password;
        if (String.valueOf(userId).length() != 4 || pwd.length() != 8) {
            return null;
        }

        for (User u : users) {
            if (u.getUserId() == userId && u.getPassword().equals(pwd)) {
                return u;
            }
        }
        return null;
    }
}
