package app.service;

import app.model.enums.Role;
import app.model.user.AdminUser;
import app.model.user.StaffUser;
import app.model.user.User;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class AuthService {

    private static final String FILE = "data/users.csv";
    private final List<User> users = new ArrayList<>();

    public AuthService() {
        load();
    }

    /* ================= LOAD ================= */

    private void load() {
        users.clear();
        File f = new File(FILE);
        if (!f.exists()) return;

        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String line;
            br.readLine(); // bỏ header
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;

                String[] p = line.split(",");
                if (p.length < 4) continue;

                String id = p[0].trim();
                String username = p[1].trim();
                String password = p[2].trim();
                Role role = Role.valueOf(p[3].trim());

                if (role == Role.ADMIN) {
                    users.add(new AdminUser(id,username,password));
                } else {
                    users.add(new StaffUser(id,username,password,role));
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /* ================= SAVE ================= */

    private void save() {
        try (PrintWriter pw = new PrintWriter(new FileWriter(FILE))) {
            pw.println("id,username,password,role");
            for (User u : users) {
                pw.printf("%s,%s,%s,%s%n",
                        u.getId(),
                        u.getUsername(),
                        u.getPassword(),
                        u.getRole()
                );
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /* ================= LOGIN ================= */

    public User login(String username, String password) {
        for (User u : users) {
            if (u.getUsername().equals(username)
                    && u.getPassword().equals(password)) {
                return u;
            }
        }
        return null;
    }

    public User findByUsername(String username) {
        for (User u : users) {
            if (u.getUsername().equals(username)) {
                return u;
            }
        }
        return null;
    }

    /* ================= CHANGE PASSWORD ================= */

    public void changePassword(String username,
                               String oldPassword,
                               String newPassword) {

        User oldUser = findByUsername(username);

        if (oldUser == null) {
            throw new IllegalArgumentException("Người dùng không tồn tại");
        }

        if (!oldUser.getPassword().equals(oldPassword)) {
            throw new IllegalArgumentException("Mật khẩu cũ không đúng");
        }

        if (newPassword.length() < 4) {
            throw new IllegalArgumentException("Mật khẩu mới phải ≥ 4 ký tự");
        }

        User newUser;
        if (oldUser.getRole() == Role.ADMIN) {
            newUser = new AdminUser(
                    oldUser.getId(),
                    oldUser.getUsername(),
                    newPassword
            );
        } else {
            newUser = new StaffUser(
                    oldUser.getId(),
                    oldUser.getUsername(),
                    newPassword,
                    oldUser.getRole()
            );
        }

        users.remove(oldUser);
        users.add(newUser);
        save();
    }
}
