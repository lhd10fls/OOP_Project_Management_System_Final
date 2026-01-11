package app.model.user;

import app.model.enums.Role;

public class StaffUser extends User {
    public StaffUser(String id, String username, String password, Role role) {
        super(id, username, password, role);
    }
}
