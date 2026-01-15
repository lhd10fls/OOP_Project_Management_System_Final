package app.ui;

import app.model.user.User;
import app.model.enums.Role;
import app.service.*;
import app.service.StatisticsService;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class MenuFrame extends JFrame {

    private final User currentUser;
    private final DishManager dishManager;
    private final TableManager tableManager;
    private final InvoiceManager invoiceManager;
    private final StaffManager staffManager;
    private final AuthService authService;

    // Colors
    private final Color PRIMARY_COLOR = new Color(52, 152, 219);
    private final Color SECONDARY_COLOR = new Color(41, 128, 185);
    private final Color BACKGROUND_COLOR = new Color(245, 245, 245);
    private final Color CARD_COLOR_1 = new Color(46, 204, 113);  // Green
    private final Color CARD_COLOR_2 = new Color(241, 196, 15);  // Yellow
    private final Color CARD_COLOR_3 = new Color(155, 89, 182);  // Purple
    private final Color CARD_COLOR_4 = new Color(231, 76, 60);   // Red
    private final Color CARD_COLOR_5 = new Color(52, 73, 94);    // Dark Blue

    // Fonts
    private final Font TITLE_FONT = new Font("Segoe UI", Font.BOLD, 28);
    private final Font WELCOME_FONT = new Font("Segoe UI", Font.PLAIN, 14);
    private final Font MENU_FONT = new Font("Segoe UI Semibold", Font.PLAIN, 16);
    private final Font ICON_FONT = new Font("Segoe UI", Font.PLAIN, 32);
    private final Font MENU_BAR_FONT = new Font("Segoe UI", Font.PLAIN, 12);

    public MenuFrame(User currentUser,
                     DishManager dishManager,
                     TableManager tableManager,
                     InvoiceManager invoiceManager,
                     StaffManager staffManager,
                     AuthService authService) {

        this.currentUser = currentUser;
        this.dishManager = dishManager;
        this.tableManager = tableManager;
        this.invoiceManager = invoiceManager;
        this.staffManager = staffManager;
        this.authService = authService;

        setTitle("🍽️ Hệ thống Quản lý Nhà hàng");
        setSize(900, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        getContentPane().setBackground(BACKGROUND_COLOR);

        initUI();
        initMenuBar();
    }

    private void initUI() {
        setLayout(new BorderLayout());

        // ===== HEADER PANEL =====
        JPanel headerPanel = createHeaderPanel();
        add(headerPanel, BorderLayout.NORTH);

        // ===== MAIN CONTENT PANEL =====
        JPanel mainPanel = createMainPanel();
        add(mainPanel, BorderLayout.CENTER);

        // ===== FOOTER PANEL =====
        JPanel footerPanel = createFooterPanel();
        add(footerPanel, BorderLayout.SOUTH);
    }

    private JPanel createHeaderPanel() {
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(PRIMARY_COLOR);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        // Left: Title
        JLabel titleLabel = new JLabel("NHÀ HÀNG HIHI");
        titleLabel.setFont(TITLE_FONT);
        titleLabel.setForeground(Color.WHITE);

        // Right: User info
        JPanel userPanel = new JPanel(new BorderLayout(10, 0));
        userPanel.setOpaque(false);

        JLabel welcomeLabel = new JLabel("Xin chào, ");
        welcomeLabel.setFont(WELCOME_FONT);
        welcomeLabel.setForeground(new Color(236, 240, 241));

        JLabel roleLabel = new JLabel("(" + getRoleDisplay(currentUser.getRole()) + ")");
        roleLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        roleLabel.setForeground(new Color(200, 200, 200));

        userPanel.add(welcomeLabel, BorderLayout.WEST);
        userPanel.add(roleLabel, BorderLayout.EAST);

        headerPanel.add(titleLabel, BorderLayout.WEST);
        headerPanel.add(userPanel, BorderLayout.EAST);

        return headerPanel;
    }

    private JPanel createMainPanel() {
        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBackground(BACKGROUND_COLOR);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;
        gbc.insets = new Insets(15, 15, 15, 15);
        gbc.weightx = 1.0;
        gbc.weighty = 1.0;

        // Row 1
        gbc.gridx = 0;
        gbc.gridy = 0;
        JButton btnDish = createMenuCard("", "QUẢN LÝ MÓN ĂN",
                "", CARD_COLOR_1);
        mainPanel.add(btnDish, gbc);

        gbc.gridx = 1;
        JButton btnTable = createMenuCard("", "QUẢN LÝ BÀN",
                "", CARD_COLOR_2);
        mainPanel.add(btnTable, gbc);

        gbc.gridx = 2;
        JButton btnInvoice = createMenuCard("", "QUẢN LÝ HÓA ĐƠN",
                "", CARD_COLOR_3);
        mainPanel.add(btnInvoice, gbc);

        // Row 2
        gbc.gridx = 0;
        gbc.gridy = 1;
        JButton btnStaff = createMenuCard("", "QUẢN LÝ NHÂN VIÊN",
                "", CARD_COLOR_4);
        mainPanel.add(btnStaff, gbc);

        gbc.gridx = 1;
        JButton btnStatistic = createMenuCard("", "THỐNG KÊ BÁO CÁO",
                "", CARD_COLOR_5);
        mainPanel.add(btnStatistic, gbc);

        gbc.gridx = 2;
        JButton btnQuickStats = createMenuCard("", "THÔNG TIN NHANH",
                "", new Color(41, 128, 185));
        mainPanel.add(btnQuickStats, gbc);

        // ===== EVENT HANDLERS =====

        btnDish.addActionListener(e ->
                new DishFrame(dishManager, currentUser).setVisible(true));

        btnTable.addActionListener(e ->
                new TableFrame(tableManager, currentUser).setVisible(true));

        btnInvoice.addActionListener(e ->
                new InvoiceFrame(invoiceManager, staffManager, currentUser).setVisible(true));

        btnStaff.addActionListener(e -> {
            if (currentUser.getRole() != Role.ADMIN) {
                showPermissionError("Chỉ ADMIN mới được quản lý nhân viên");
                return;
            }
            new StaffFrame(staffManager, currentUser).setVisible(true);
        });

        btnStatistic.addActionListener(e ->
                new StatisticFrame(invoiceManager).setVisible(true));

        btnQuickStats.addActionListener(e ->
                showQuickStats());

        return mainPanel;
    }

    private JPanel createFooterPanel() {
        JPanel footerPanel = new JPanel(new BorderLayout());
        footerPanel.setBackground(new Color(52, 73, 94));
        footerPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        // Left: Status
        JLabel statusLabel = new JLabel("✅ Hệ thống đang hoạt động");
        statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        statusLabel.setForeground(new Color(200, 200, 200));

        // Center: Stats
        int totalDishes = dishManager.getAll().size();
        int totalInvoices = invoiceManager.getAll().size();
        int totalStaff = staffManager.getAll().size();

        JLabel statsLabel = new JLabel(String.format(
                "📊 Tổng món: %d | Hóa đơn: %d | Nhân viên: %d",
                totalDishes, totalInvoices, totalStaff
        ));
        statsLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        statsLabel.setForeground(new Color(200, 200, 200));
        statsLabel.setHorizontalAlignment(SwingConstants.CENTER);

        // Right: Time
        JLabel timeLabel = new JLabel(getCurrentDateTime());
        timeLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        timeLabel.setForeground(new Color(200, 200, 200));

        // Update time every second
        Timer timer = new Timer(1000, e -> timeLabel.setText(getCurrentDateTime()));
        timer.start();

        footerPanel.add(statusLabel, BorderLayout.WEST);
        footerPanel.add(statsLabel, BorderLayout.CENTER);
        footerPanel.add(timeLabel, BorderLayout.EAST);

        return footerPanel;
    }

    private JButton createMenuCard(String icon, String title, String description, Color color) {
        JButton card = new JButton();
        card.setLayout(new BorderLayout());
        card.setBackground(color);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(color.darker(), 2),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));
        card.setFocusPainted(false);
        card.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Icon
        JLabel iconLabel = new JLabel(icon);
        iconLabel.setFont(ICON_FONT);
        iconLabel.setForeground(Color.WHITE);
        iconLabel.setHorizontalAlignment(SwingConstants.LEFT);

        // Title
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(MENU_FONT);
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setHorizontalAlignment(SwingConstants.LEFT);

        // Description
        JLabel descLabel = new JLabel("<html><div style='width: 180px'>" + description + "</div></html>");
        descLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        descLabel.setForeground(new Color(240, 240, 240));

        // Layout
        JPanel textPanel = new JPanel(new BorderLayout(5, 5));
        textPanel.setOpaque(false);
        textPanel.add(titleLabel, BorderLayout.NORTH);
        textPanel.add(descLabel, BorderLayout.CENTER);

        card.add(iconLabel, BorderLayout.NORTH);
        card.add(textPanel, BorderLayout.CENTER);

        // Hover effect
        card.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                card.setBackground(color.brighter());
                card.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(color.darker().darker(), 2),
                        BorderFactory.createEmptyBorder(20, 20, 20, 20)
                ));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                card.setBackground(color);
                card.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(color.darker(), 2),
                        BorderFactory.createEmptyBorder(20, 20, 20, 20)
                ));
            }

            @Override
            public void mousePressed(MouseEvent e) {
                card.setBackground(color.darker());
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                card.setBackground(color.brighter());
            }
        });

        return card;
    }

    /* ================= MENU BAR ================= */
    private void initMenuBar() {
        JMenuBar bar = new JMenuBar();
        bar.setBackground(Color.WHITE);
        bar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(200, 200, 200)));

        // Account menu
        JMenu menuAccount = new JMenu("" + currentUser.getUsername());
        menuAccount.setFont(MENU_BAR_FONT);
        menuAccount.setForeground(new Color(60, 60, 60));

        // Change password item
        JMenuItem miChangePass = new JMenuItem("Đổi mật khẩu");
        miChangePass.setFont(MENU_BAR_FONT);

        // Logout item
        JMenuItem miLogout = new JMenuItem("Đăng xuất");
        miLogout.setFont(MENU_BAR_FONT);

        // About item
        JMenuItem miAbout = new JMenuItem("Thông tin ứng dụng");
        miAbout.setFont(MENU_BAR_FONT);

        menuAccount.add(miChangePass);
        menuAccount.addSeparator();
        menuAccount.add(miAbout);
        menuAccount.addSeparator();
        menuAccount.add(miLogout);

        // System menu
        JMenu menuSystem = new JMenu("Hệ thống");
        menuSystem.setFont(MENU_BAR_FONT);
        menuSystem.setForeground(new Color(60, 60, 60));

        JMenuItem miRefresh = new JMenuItem("🔄 Làm mới");
        miRefresh.setFont(MENU_BAR_FONT);

        JMenuItem miExit = new JMenuItem("Thoát ứng dụng");
        miExit.setFont(MENU_BAR_FONT);

        menuSystem.add(miRefresh);
        menuSystem.addSeparator();
        menuSystem.add(miExit);

        bar.add(menuAccount);
        bar.add(Box.createHorizontalStrut(20));
        bar.add(menuSystem);
        setJMenuBar(bar);

        // ===== EVENT HANDLERS =====

        // Change password
        miChangePass.addActionListener(e ->
                new ChangePasswordDialog(this, authService, currentUser).setVisible(true)
        );

        // Logout
        miLogout.addActionListener(e -> {
            int ok = JOptionPane.showConfirmDialog(
                    this,
                    "<html><b>Bạn có chắc chắn muốn đăng xuất?</b></html>",
                    "Xác nhận đăng xuất",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.QUESTION_MESSAGE
            );
            if (ok == JOptionPane.YES_OPTION) {
                dispose();
                new LoginFrame(
                        authService,
                        () -> System.exit(0),
                        user -> new MenuFrame(
                                user,
                                dishManager,
                                tableManager,
                                invoiceManager,
                                staffManager,
                                authService
                        ).setVisible(true)
                ).setVisible(true);
            }
        });

        // About
        miAbout.addActionListener(e -> {
            JOptionPane.showMessageDialog(this,
                    "<html><div style='text-align: center;'>"
                            + "<h2 style='color: #3498db;'>🍽️ NHÀ HÀNG DELICIOUS</h2>"
                            + "<p><b>Phiên bản:</b> 2.0.0</p>"
                            + "<p><b>Phát triển bởi:</b> Team Restaurant Management</p>"
                            + "<p><b>Chức năng chính:</b></p>"
                            + "<ul style='text-align: left;'>"
                            + "<li>Quản lý món ăn và thực đơn</li>"
                            + "<li>Quản lý bàn và đặt chỗ</li>"
                            + "<li>Quản lý hóa đơn và thanh toán</li>"
                            + "<li>Quản lý nhân viên</li>"
                            + "<li>Thống kê và báo cáo</li>"
                            + "</ul></div></html>",
                    "Thông tin ứng dụng",
                    JOptionPane.INFORMATION_MESSAGE);
        });

        // Refresh
        miRefresh.addActionListener(e -> {
            // Refresh frame by recreating it
            dispose();
            new MenuFrame(currentUser, dishManager, tableManager,
                    invoiceManager, staffManager, authService).setVisible(true);
        });

        // Exit application
        miExit.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(this,
                    "<html><b>Bạn có chắc muốn thoát ứng dụng?</b><br>"
                            + "Tất cả dữ liệu chưa lưu sẽ bị mất.</html>",
                    "Xác nhận thoát",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE);

            if (confirm == JOptionPane.YES_OPTION) {
                System.exit(0);
            }
        });
    }

    /* ================= HELPER METHODS ================= */

    private String getRoleDisplay(Role role) {
        switch (role) {
            case ADMIN:
                return "Quản trị viên";
            case STAFF:
                return "Nhân viên";
            default:
                return "Khách";
        }
    }

    private String getCurrentDateTime() {
        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("HH:mm:ss dd/MM/yyyy");
        return sdf.format(new java.util.Date());
    }

    private void showPermissionError(String message) {
        JOptionPane.showMessageDialog(this,
                "<html><div style='text-align: center;'>"
                        + "<b style='color: #e74c3c;'> Không có quyền truy cập!</b><br><br>"
                        + message + "</div></html>",
                "Lỗi phân quyền",
                JOptionPane.WARNING_MESSAGE);
    }

    private void showQuickStats() {
        int totalDishes = dishManager.getAll().size();
        int totalTables = tableManager.getAll().size();
        int totalInvoices = invoiceManager.getAll().size();
        int totalStaff = staffManager.getAll().size();

        // Calculate today's revenue
        double todayRevenue = invoiceManager.getAll().stream()
                .filter(inv -> inv.getCreatedAt() != null)
                .filter(inv -> inv.getCreatedAt().toLocalDate().equals(java.time.LocalDate.now()))
                .mapToDouble(app.model.Invoice::getTotal)
                .sum();

        JOptionPane.showMessageDialog(this,
                "<html><div style='text-align: center;'>"
                        + "<h3 style='color: #3498db;'> THỐNG KÊ NHANH</h3>"
                        + "<div style='text-align: left; margin: 20px;'>"
                        + "<p><b> Tổng số món ăn:</b> " + totalDishes + "</p>"
                        + "<p><b> Tổng số bàn:</b> " + totalTables + "</p>"
                        + "<p><b> Tổng số hóa đơn:</b> " + totalInvoices + "</p>"
                        + "<p><b> Tổng số nhân viên:</b> " + totalStaff + "</p>"
                        + "<p><b> Doanh thu hôm nay:</b> " + String.format("%,.0f", todayRevenue) + " VNĐ</p>"
                        + "<p><b> Vai trò:</b> " + getRoleDisplay(currentUser.getRole()) + "</p>"
                        + "</div></div></html>",
                "⚡ Thông tin nhanh",
                JOptionPane.INFORMATION_MESSAGE);
    }
}