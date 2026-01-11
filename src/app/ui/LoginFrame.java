package app.ui;

import app.model.user.User;
import app.service.AuthService;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

public class LoginFrame extends JFrame {

    // Colors
    private final Color PRIMARY_COLOR = new Color(52, 152, 219);
    private final Color SECONDARY_COLOR = new Color(41, 128, 185);
    private final Color BACKGROUND_COLOR = new Color(240, 248, 255);
    private final Color SUCCESS_COLOR = new Color(46, 204, 113);
    private final Color DANGER_COLOR = new Color(231, 76, 60);
    private final Color INPUT_BORDER_COLOR = new Color(200, 200, 200);

    // Fonts
    private final Font TITLE_FONT = new Font("Segoe UI", Font.BOLD, 28);
    private final Font SUBTITLE_FONT = new Font("Segoe UI", Font.PLAIN, 14);
    private final Font LABEL_FONT = new Font("Segoe UI Semibold", Font.PLAIN, 13);
    private final Font INPUT_FONT = new Font("Segoe UI", Font.PLAIN, 14);
    private final Font BUTTON_FONT = new Font("Segoe UI Semibold", Font.PLAIN, 14);

    public LoginFrame(AuthService authService, Runnable onExit, java.util.function.Consumer<User> onLoginSuccess) {
        setTitle("Hệ thống Quản lý Nhà hàng - Đăng nhập");
        setSize(450, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        getContentPane().setBackground(BACKGROUND_COLOR);

        initUI(authService, onExit, onLoginSuccess);
    }

    private void initUI(AuthService authService, Runnable onExit, java.util.function.Consumer<User> onLoginSuccess) {
        setLayout(new BorderLayout());

        // ===== HEADER PANEL =====
        JPanel headerPanel = createHeaderPanel();
        add(headerPanel, BorderLayout.NORTH);

        // ===== MAIN PANEL =====
        JPanel mainPanel = createMainPanel(authService, onExit, onLoginSuccess);
        add(mainPanel, BorderLayout.CENTER);

        // ===== FOOTER PANEL =====
        JPanel footerPanel = createFooterPanel();
        add(footerPanel, BorderLayout.SOUTH);
    }

    private JPanel createHeaderPanel() {
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(PRIMARY_COLOR);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(25, 30, 25, 30));

        // Title
        JLabel titleLabel = new JLabel("NHÀ HÀNG HIHI");
        titleLabel.setFont(TITLE_FONT);
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);

        // Subtitle
        JLabel subtitleLabel = new JLabel("Hệ thống quản lý nhà hàng");
        subtitleLabel.setFont(SUBTITLE_FONT);
        subtitleLabel.setForeground(new Color(236, 240, 241));
        subtitleLabel.setHorizontalAlignment(SwingConstants.CENTER);

        // Icon
        JLabel iconLabel = new JLabel("");
        iconLabel.setFont(new Font("Segoe UI", Font.PLAIN, 48));
        iconLabel.setHorizontalAlignment(SwingConstants.CENTER);

        headerPanel.add(iconLabel, BorderLayout.NORTH);
        headerPanel.add(titleLabel, BorderLayout.CENTER);
        headerPanel.add(subtitleLabel, BorderLayout.SOUTH);

        return headerPanel;
    }

    private JPanel createMainPanel(AuthService authService, Runnable onExit, java.util.function.Consumer<User> onLoginSuccess) {
        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBackground(Color.WHITE);
        mainPanel.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(220, 220, 220), 1, true),
                BorderFactory.createEmptyBorder(30, 40, 30, 40)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(8, 0, 20, 0);

        // Login title
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        JLabel loginTitle = new JLabel("ĐĂNG NHẬP HỆ THỐNG");
        loginTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        loginTitle.setForeground(new Color(44, 62, 80));
        loginTitle.setHorizontalAlignment(SwingConstants.CENTER);
        mainPanel.add(loginTitle, gbc);

        // Username section
        gbc.gridy = 1; gbc.gridwidth = 2; gbc.insets = new Insets(0, 0, 5, 0);
        JLabel userLabel = new JLabel("Tên đăng nhập:");
        userLabel.setFont(LABEL_FONT);
        userLabel.setForeground(new Color(60, 60, 60));
        mainPanel.add(userLabel, gbc);

        gbc.gridy = 2; gbc.insets = new Insets(0, 0, 15, 0);
        JTextField tfUser = createStyledTextField();
        tfUser.setToolTipText("Nhập tên đăng nhập của bạn");
        // Auto-fill demo account (remove in production)
        tfUser.setText("admin");
        mainPanel.add(tfUser, gbc);

        // Password section
        gbc.gridy = 3; gbc.insets = new Insets(0, 0, 5, 0);
        JLabel passLabel = new JLabel("Mật khẩu:");
        passLabel.setFont(LABEL_FONT);
        passLabel.setForeground(new Color(60, 60, 60));
        mainPanel.add(passLabel, gbc);

        gbc.gridy = 4; gbc.insets = new Insets(0, 0, 25, 0);
        JPasswordField tfPass = createStyledPasswordField();
        tfPass.setToolTipText("Nhập mật khẩu của bạn");
        // Auto-fill demo password (remove in production)
        tfPass.setText("admin123");
        mainPanel.add(tfPass, gbc);

        // Remember me checkbox
        gbc.gridy = 5; gbc.gridwidth = 2; gbc.insets = new Insets(0, 0, 20, 0);
        JCheckBox rememberCheck = new JCheckBox("Ghi nhớ đăng nhập");
        rememberCheck.setFont(LABEL_FONT);
        rememberCheck.setBackground(Color.WHITE);
        rememberCheck.setFocusPainted(false);
        rememberCheck.setSelected(true);
        mainPanel.add(rememberCheck, gbc);

        // Buttons panel
        gbc.gridy = 6; gbc.gridwidth = 2; gbc.insets = new Insets(0, 0, 0, 0);
        JPanel buttonPanel = new JPanel(new GridLayout(1, 2, 15, 0));
        buttonPanel.setBackground(Color.WHITE);

        JButton btnExit = createStyledButton("Thoát", DANGER_COLOR, 140, 45);
        JButton btnLogin = createStyledButton("Đăng nhập", SUCCESS_COLOR, 140, 45);

        buttonPanel.add(btnExit);
        buttonPanel.add(btnLogin);

        mainPanel.add(buttonPanel, gbc);

        // ===== EVENT HANDLERS =====

        // Login button action
        btnLogin.addActionListener(e -> performLogin(authService, tfUser, tfPass, onLoginSuccess));

        // Exit button action
        btnExit.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(this,
                    "<html><b>Bạn có chắc muốn thoát ứng dụng?</b></html>",
                    "Xác nhận thoát",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.QUESTION_MESSAGE);

            if (confirm == JOptionPane.YES_OPTION) {
                onExit.run();
                dispose();
            }
        });

        // Enter key to login
        KeyAdapter enterKeyListener = new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    performLogin(authService, tfUser, tfPass, onLoginSuccess);
                }
            }
        };

        tfUser.addKeyListener(enterKeyListener);
        tfPass.addKeyListener(enterKeyListener);

        // Focus on password field (since username is auto-filled)
        SwingUtilities.invokeLater(() -> tfPass.requestFocusInWindow());

        return mainPanel;
    }

    private JPanel createFooterPanel() {
        JPanel footerPanel = new JPanel(new BorderLayout());
        footerPanel.setBackground(new Color(245, 245, 245));
        footerPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        // Copyright
        JLabel copyrightLabel = new JLabel("2026 Nhà hàng HIHI. Phiên bản 1.0.0");
        copyrightLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        copyrightLabel.setForeground(new Color(100, 100, 100));
        copyrightLabel.setHorizontalAlignment(SwingConstants.CENTER);

        // Support info
        JLabel supportLabel = new JLabel("Xin chào quý khách");
        supportLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        supportLabel.setForeground(new Color(100, 100, 100));
        supportLabel.setHorizontalAlignment(SwingConstants.CENTER);

        footerPanel.add(copyrightLabel, BorderLayout.NORTH);
        footerPanel.add(supportLabel, BorderLayout.SOUTH);

        return footerPanel;
    }

    private JTextField createStyledTextField() {
        JTextField field = new JTextField(20);
        field.setFont(INPUT_FONT);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(INPUT_BORDER_COLOR, 1),
                BorderFactory.createEmptyBorder(10, 15, 10, 15)
        ));
        field.setBackground(new Color(250, 250, 250));

        // Add focus listener for animation
        field.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override
            public void focusGained(java.awt.event.FocusEvent evt) {
                field.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(PRIMARY_COLOR, 2),
                        BorderFactory.createEmptyBorder(9, 14, 9, 14)
                ));
                field.setBackground(Color.WHITE);
            }

            @Override
            public void focusLost(java.awt.event.FocusEvent evt) {
                field.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(INPUT_BORDER_COLOR, 1),
                        BorderFactory.createEmptyBorder(10, 15, 10, 15)
                ));
                field.setBackground(new Color(250, 250, 250));
            }
        });

        return field;
    }

    private JPasswordField createStyledPasswordField() {
        JPasswordField field = new JPasswordField(20);
        field.setFont(INPUT_FONT);
        field.setEchoChar('•');
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(INPUT_BORDER_COLOR, 1),
                BorderFactory.createEmptyBorder(10, 15, 10, 15)
        ));
        field.setBackground(new Color(250, 250, 250));

        // Add toggle password visibility button
        JButton toggleButton = new JButton("👁️");
        toggleButton.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        toggleButton.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        toggleButton.setBackground(Color.WHITE);
        toggleButton.setFocusPainted(false);
        toggleButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        toggleButton.setToolTipText("Hiện/Ẩn mật khẩu");


        // Add focus listener for animation
        field.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override
            public void focusGained(java.awt.event.FocusEvent evt) {
                field.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(PRIMARY_COLOR, 2),
                        BorderFactory.createEmptyBorder(9, 14, 9, 14)
                ));
                field.setBackground(Color.WHITE);
            }

            @Override
            public void focusLost(java.awt.event.FocusEvent evt) {
                field.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(INPUT_BORDER_COLOR, 1),
                        BorderFactory.createEmptyBorder(10, 15, 10, 15)
                ));
                field.setBackground(new Color(250, 250, 250));
            }
        });

        return field;
    }

    private JButton createStyledButton(String text, Color bgColor, int width, int height) {
        JButton button = new JButton(text);
        button.setFont(BUTTON_FONT);
        button.setBackground(bgColor);
        button.setForeground(Color.WHITE);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(bgColor.darker(), 1),
                BorderFactory.createEmptyBorder(10, 20, 10, 20)
        ));
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(width, height));

        // Add hover effect
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(bgColor.brighter());
                button.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(bgColor.darker(), 1),
                        BorderFactory.createEmptyBorder(10, 20, 10, 20)
                ));
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(bgColor);
                button.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(bgColor.darker(), 1),
                        BorderFactory.createEmptyBorder(10, 20, 10, 20)
                ));
            }

            @Override
            public void mousePressed(java.awt.event.MouseEvent evt) {
                button.setBackground(bgColor.darker());
            }

            @Override
            public void mouseReleased(java.awt.event.MouseEvent evt) {
                button.setBackground(bgColor.brighter());
            }
        });

        return button;
    }

    private void performLogin(AuthService authService, JTextField tfUser, JPasswordField tfPass,
                              java.util.function.Consumer<User> onLoginSuccess) {
        String username = tfUser.getText().trim();
        String password = new String(tfPass.getPassword());

        // Validation
        if (username.isEmpty() || password.isEmpty()) {
            showErrorMessage("Vui lòng nhập đầy đủ tên đăng nhập và mật khẩu!");
            if (username.isEmpty()) {
                tfUser.requestFocusInWindow();
            } else {
                tfPass.requestFocusInWindow();
            }
            return;
        }

        // Perform login immediately
        User user = authService.login(username, password);

        if (user == null) {
            // Login failed
            playShakeAnimation(tfUser, tfPass);
            showErrorMessage("Tên đăng nhập hoặc mật khẩu không đúng!");
            tfPass.setText("");
            tfPass.requestFocusInWindow();
        } else {
            // Login success
            showSuccessMessage("Đăng nhập thành công!");
            onLoginSuccess.accept(user);
            dispose();
        }
    }

    private void playShakeAnimation(JTextField tfUser, JPasswordField tfPass) {
        Timer timer = new Timer(50, null);
        final int[] shakeCount = {0};
        final int[] originalX = {tfUser.getX()};

        timer.addActionListener(e -> {
            if (shakeCount[0] < 10) {
                int offset = (shakeCount[0] % 2 == 0) ? 10 : -10;
                tfUser.setLocation(originalX[0] + offset, tfUser.getY());
                tfPass.setLocation(originalX[0] + offset, tfPass.getY());
                shakeCount[0]++;
            } else {
                tfUser.setLocation(originalX[0], tfUser.getY());
                tfPass.setLocation(originalX[0], tfPass.getY());
                timer.stop();
            }
        });

        timer.start();
    }

    private void showErrorMessage(String message) {
        JOptionPane.showMessageDialog(this,
                "<html><div style='text-align: center;'>"
                        + "<b style='color: #e74c3c; font-size: 16px;'>❌ Đăng nhập thất bại</b><br><br>"
                        + message + "</div></html>",
                "Lỗi đăng nhập",
                JOptionPane.ERROR_MESSAGE);
    }

    private void showSuccessMessage(String message) {
        JOptionPane.showMessageDialog(this,
                "<html><div style='text-align: center;'>"
                        + "<b style='color: #2ecc71; font-size: 16px;'>✅ Đăng nhập thành công</b><br><br>"
                        + message + "</div></html>",
                "Thành công",
                JOptionPane.INFORMATION_MESSAGE);
    }
}