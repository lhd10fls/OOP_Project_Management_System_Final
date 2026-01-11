package app;

import app.model.user.User;
import app.service.*;
import app.ui.LoginFrame;
import app.ui.MenuFrame;

import javax.swing.*;

public class Main {

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            // ===== INIT MANAGERS =====
            DishManager dishManager = new DishManager();
            TableManager tableManager = new TableManager();
            StaffManager staffManager = new StaffManager();
            InvoiceManager invoiceManager =
                    new InvoiceManager(dishManager, tableManager);

            AuthService authService = new AuthService();

            // ===== DÙNG MẢNG ĐỂ FIX LỖI LAMBDA =====
            final LoginFrame[] loginFrameHolder = new LoginFrame[1];

            loginFrameHolder[0] = new LoginFrame(
                    authService,

                    // onCancel
                    () -> System.exit(0),

                    // onLoginSuccess
                    (User user) -> {
                        loginFrameHolder[0].dispose();

                        new MenuFrame(
                                user,
                                dishManager,
                                tableManager,
                                invoiceManager,
                                staffManager,
                                authService
                        ).setVisible(true);
                    }
            );

            loginFrameHolder[0].setVisible(true);
        });
    }
}
