package app.model.user;

import app.model.enums.Role;

public class AdminUser extends User {
    public AdminUser(String id, String username, String password) {
        super(id, username, password, Role.ADMIN);
    }
}
