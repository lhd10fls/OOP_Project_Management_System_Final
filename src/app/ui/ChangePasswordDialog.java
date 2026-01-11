package app.ui;

import app.model.user.User;
import app.service.AuthService;

import javax.swing.*;
import java.awt.*;

public class ChangePasswordDialog extends JDialog {

    public ChangePasswordDialog(JFrame parent,
                                AuthService authService,
                                User currentUser) {
        super(parent, "🔐 Đổi Mật Khẩu", true);

        setSize(600, 500);
        setLocationRelativeTo(parent);
        getContentPane().setBackground(new Color(248, 249, 250));
        setLayout(new BorderLayout(10, 10));

        // Tạo main panel với background
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBackground(new Color(248, 249, 250));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Tạo các password field với style đẹp
        JPasswordField pfOld = createStyledPasswordField();
        JPasswordField pfNew = createStyledPasswordField();
        JPasswordField pfConfirm = createStyledPasswordField();

        // Panel center với GridBagLayout để căn chỉnh đẹp hơn
        JPanel center = new JPanel(new GridBagLayout());
        center.setBackground(Color.WHITE);
        center.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 220, 220), 1, true),
                BorderFactory.createEmptyBorder(25, 25, 25, 25)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 10, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        // Mật khẩu cũ
        gbc.gridx = 0;
        gbc.gridy = 0;
        JLabel lblOld = createStyledLabel("🔑 Mật khẩu cũ:");
        center.add(lblOld, gbc);

        gbc.gridy = 1;
        center.add(pfOld, gbc);

        // Mật khẩu mới
        gbc.gridy = 2;
        JLabel lblNew = createStyledLabel("🆕 Mật khẩu mới:");
        center.add(lblNew, gbc);

        gbc.gridy = 3;
        center.add(pfNew, gbc);

        // Xác nhận mật khẩu
        gbc.gridy = 4;
        JLabel lblConfirm = createStyledLabel("✓ Xác nhận mật khẩu:");
        center.add(lblConfirm, gbc);

        gbc.gridy = 5;
        center.add(pfConfirm, gbc);

        // Panel button với style đẹp
        JPanel south = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        south.setBackground(new Color(248, 249, 250));
        south.setBorder(BorderFactory.createEmptyBorder(15, 0, 0, 0));

        JButton btnCancel = createStyledButton("Hủy", new Color(108, 117, 125));
        JButton btnOk = createStyledButton("Xác nhận", new Color(40, 167, 69));

        south.add(btnCancel);
        south.add(btnOk);

        mainPanel.add(center, BorderLayout.CENTER);
        mainPanel.add(south, BorderLayout.SOUTH);
        add(mainPanel);

        // Action listeners
        btnCancel.addActionListener(e -> dispose());

        btnOk.addActionListener(e -> {
            String oldPass = new String(pfOld.getPassword()).trim();
            String newPass = new String(pfNew.getPassword()).trim();
            String confirm = new String(pfConfirm.getPassword()).trim();

            if (oldPass.isEmpty() || newPass.isEmpty()) {
                showErrorDialog("Vui lòng nhập đầy đủ thông tin!");
                pfOld.requestFocus();
                return;
            }
            if (!newPass.equals(confirm)) {
                showErrorDialog("Mật khẩu xác nhận không khớp!");
                pfConfirm.setText("");
                pfConfirm.requestFocus();
                return;
            }

            try {
                authService.changePassword(
                        currentUser.getUsername(),
                        oldPass,
                        newPass
                );
                showSuccessDialog("✅ Đổi mật khẩu thành công!");
                dispose();
            } catch (Exception ex) {
                showErrorDialog(ex.getMessage());
            }
        });
    }

    // Helper method để tạo password field có style
    private JPasswordField createStyledPasswordField() {
        JPasswordField pf = new JPasswordField();
        pf.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        pf.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(206, 212, 218), 1),
                BorderFactory.createEmptyBorder(10, 12, 10, 12)
        ));
        pf.setBackground(new Color(255, 255, 255));
        pf.setEchoChar('•');
        return pf;
    }

    // Helper method để tạo label có style
    private JLabel createStyledLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 13));
        label.setForeground(new Color(73, 80, 87));
        return label;
    }

    // Helper method để tạo button có style
    private JButton createStyledButton(String text, Color bgColor) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setBackground(bgColor);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(bgColor.darker(), 1),
                BorderFactory.createEmptyBorder(10, 25, 10, 25)
        ));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Hiệu ứng hover
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(bgColor.darker());
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(bgColor);
            }
        });

        return button;
    }

    // Helper method để hiển thị dialog lỗi
    private void showErrorDialog(String message) {
        JOptionPane.showMessageDialog(this,
                message,
                "⚠️ Lỗi",
                JOptionPane.ERROR_MESSAGE);
    }

    // Helper method để hiển thị dialog thành công
    private void showSuccessDialog(String message) {
        JOptionPane.showMessageDialog(this,
                message,
                "✅ Thành công",
                JOptionPane.INFORMATION_MESSAGE);
    }
}