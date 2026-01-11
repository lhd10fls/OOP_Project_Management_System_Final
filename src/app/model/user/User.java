package app.model.user;

import app.model.enums.Role;

public class User {

    protected String id;
    protected String username;
    protected String password;
    protected Role role;

    public User(String id, String username, String password, Role role) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.role = role;
    }

    public String getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    public Role getRole() {
        return role;
    }

    // 👇 BẮT BUỘC cho đổi mật khẩu
    public void setPassword(String password) {
        this.password = password;
    }
}
