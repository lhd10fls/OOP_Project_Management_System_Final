package app.ui;

import app.model.Invoice;
import app.model.Staff;
import app.model.enums.InvoiceStatus;
import app.model.enums.Role;
import app.model.user.User;
import app.service.InvoiceManager;
import app.service.StaffManager;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

public class InvoiceFrame extends JFrame {

    private final InvoiceManager invoiceManager;
    private final StaffManager staffManager;
    private final User currentUser;

    private JTable tblInvoice;
    private DefaultTableModel model;
    private JComboBox<Staff> cbStaff;
    private JComboBox<String> cbFilterStatus;
    private JTextField txtFilterTable;
    private JTextField txtFilterDate;

    // Colors
    private final Color PRIMARY_COLOR = new Color(52, 152, 219);
    private final Color SECONDARY_COLOR = new Color(41, 128, 185);
    private final Color BACKGROUND_COLOR = new Color(245, 245, 245);
    private final Color TABLE_HEADER_COLOR = new Color(52, 73, 94);
    private final Color SUCCESS_COLOR = new Color(46, 204, 113);
    private final Color WARNING_COLOR = new Color(241, 196, 15);
    private final Color DANGER_COLOR = new Color(231, 76, 60);
    private final Color INFO_COLOR = new Color(155, 89, 182);

    // Fonts
    private final Font TITLE_FONT = new Font("Segoe UI", Font.BOLD, 24);
    private final Font HEADER_FONT = new Font("Segoe UI Semibold", Font.BOLD, 14);
    private final Font REGULAR_FONT = new Font("Segoe UI", Font.PLAIN, 13);
    private final Font BUTTON_FONT = new Font("Segoe UI Semibold", Font.PLAIN, 13);
    private final Font TABLE_FONT = new Font("Segoe UI", Font.PLAIN, 12);

    // Format
    private final NumberFormat currencyFormat = NumberFormat.getCurrencyInstance(new Locale("vi", "VN"));
    private final DateTimeFormatter dateFormat = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public InvoiceFrame(InvoiceManager invoiceManager,
                        StaffManager staffManager,
                        User currentUser) {

        this.invoiceManager = invoiceManager;
        this.staffManager = staffManager;
        this.currentUser = currentUser;

        setTitle("Quản lý Hóa đơn - " + currentUser.getUsername());
        setSize(1100, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        getContentPane().setBackground(BACKGROUND_COLOR);

        initUI();
        loadInvoiceTable();
        applyRolePermission();
    }

    // ================= UI =================
    private void initUI() {
        setLayout(new BorderLayout(10, 10));

        // ===== HEADER PANEL =====
        JPanel headerPanel = createHeaderPanel();
        add(headerPanel, BorderLayout.NORTH);

        // ===== MAIN CONTENT PANEL =====
        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBackground(BACKGROUND_COLOR);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // ===== FILTER PANEL =====
        JPanel filterPanel = createFilterPanel();
        mainPanel.add(filterPanel, BorderLayout.NORTH);

        // ===== TABLE PANEL =====
        JPanel tablePanel = createTablePanel();
        mainPanel.add(tablePanel, BorderLayout.CENTER);

        // ===== STATS PANEL =====
        JPanel statsPanel = createStatsPanel();
        mainPanel.add(statsPanel, BorderLayout.SOUTH);

        add(mainPanel, BorderLayout.CENTER);

        // ===== ACTION PANEL =====
        JPanel actionPanel = createActionPanel();
        add(actionPanel, BorderLayout.SOUTH);

        initAction();
    }

    private JPanel createHeaderPanel() {
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(PRIMARY_COLOR);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(15, 25, 15, 25));

        // Title
        JLabel title = new JLabel("QUẢN LÝ HÓA ĐƠN");
        title.setFont(TITLE_FONT);
        title.setForeground(Color.WHITE);

        // User info
        JPanel userPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        userPanel.setOpaque(false);

        JLabel userLabel = new JLabel("Người dùng:" );
        userLabel.setFont(REGULAR_FONT);
        userLabel.setForeground(new Color(236, 240, 241));

        JLabel roleLabel = new JLabel("(" + currentUser.getRole() + ")");
        roleLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        roleLabel.setForeground(new Color(200, 200, 200));

        userPanel.add(userLabel);
        userPanel.add(roleLabel);

        headerPanel.add(title, BorderLayout.WEST);
        headerPanel.add(userPanel, BorderLayout.EAST);

        return headerPanel;
    }

    private JPanel createFilterPanel() {
        JPanel filterPanel = new JPanel(new GridBagLayout());
        filterPanel.setBackground(Color.WHITE);
        filterPanel.setBorder(BorderFactory.createCompoundBorder(
                new TitledBorder(
                        new LineBorder(new Color(200, 200, 200), 1),
                        "Lọc hóa đơn",
                        TitledBorder.LEFT,
                        TitledBorder.TOP,
                        HEADER_FONT,
                        PRIMARY_COLOR
                ),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);

        // Table filter
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.2;
        filterPanel.add(createFormLabel("Bàn số:"), gbc);

        gbc.gridx = 1; gbc.weightx = 0.3;
        txtFilterTable = new JTextField(10);
        txtFilterTable.setFont(REGULAR_FONT);
        txtFilterTable.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
        filterPanel.add(txtFilterTable, gbc);

        // Date filter
        gbc.gridx = 2; gbc.weightx = 0.2;
        filterPanel.add(createFormLabel("Ngày (dd/MM):"), gbc);

        gbc.gridx = 3; gbc.weightx = 0.3;
        txtFilterDate = new JTextField(10);
        txtFilterDate.setFont(REGULAR_FONT);
        txtFilterDate.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
        filterPanel.add(txtFilterDate, gbc);

        // Status filter
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0.2;
        filterPanel.add(createFormLabel("Trạng thái:"), gbc);

        gbc.gridx = 1; gbc.weightx = 0.3;
        cbFilterStatus = new JComboBox<>(new String[]{"Tất cả", "PROCESSING", "PAID", "CANCELLED"});
        cbFilterStatus.setFont(REGULAR_FONT);
        filterPanel.add(cbFilterStatus, gbc);

        // Staff combo
        gbc.gridx = 2; gbc.weightx = 0.2;
        filterPanel.add(createFormLabel("Nhân viên phục vụ:"), gbc);

        gbc.gridx = 3; gbc.weightx = 0.3;
        cbStaff = new JComboBox<>();
        cbStaff.setFont(REGULAR_FONT);
        loadStaffCombo();
        filterPanel.add(cbStaff, gbc);

        // Filter button
        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 4;
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        buttonPanel.setBackground(Color.WHITE);

        JButton btnFilter = createStyledButton("Lọc", SECONDARY_COLOR);
        JButton btnClearFilter = createStyledButton("Xóa lọc", new Color(149, 165, 166));

        btnFilter.setPreferredSize(new Dimension(120, 35));
        btnClearFilter.setPreferredSize(new Dimension(120, 35));

        btnFilter.addActionListener(e -> loadInvoiceTable());
        btnClearFilter.addActionListener(e -> {
            txtFilterTable.setText("");
            txtFilterDate.setText("");
            cbFilterStatus.setSelectedIndex(0);
            loadInvoiceTable();
        });

        buttonPanel.add(btnFilter);
        buttonPanel.add(btnClearFilter);

        filterPanel.add(buttonPanel, gbc);
        return filterPanel;
    }

    private JPanel createTablePanel() {
        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBackground(Color.WHITE);
        tablePanel.setBorder(BorderFactory.createCompoundBorder(
                new TitledBorder(
                        new LineBorder(new Color(200, 200, 200), 1),
                        "Danh sách hóa đơn",
                        TitledBorder.LEFT,
                        TitledBorder.TOP,
                        HEADER_FONT,
                        PRIMARY_COLOR
                ),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));

        // Create table model
        model = new DefaultTableModel(
                new Object[]{"ID", "Bàn", "Thời gian", "Trạng thái", "Nhân viên TT", "Tổng tiền"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
            @Override
            public Class<?> getColumnClass(int columnIndex) {
                return columnIndex == 5 ? Double.class : String.class;
            }
        };

        // Create table
        tblInvoice = new JTable(model) {
            @Override
            public Component prepareRenderer(javax.swing.table.TableCellRenderer renderer, int row, int column) {
                Component c = super.prepareRenderer(renderer, row, column);
                if (!isRowSelected(row)) {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : new Color(248, 249, 250));
                }

                // Color based on status
                if (column == 3) {
                    String status = getValueAt(row, 3).toString();
                    switch (status) {
                        case "ĐÃ_THANH_TOÁN":
                            c.setForeground(SUCCESS_COLOR);
                            break;
                        case "CHỜ_THANH_TOÁN":
                            c.setForeground(WARNING_COLOR);
                            break;
                        case "ĐÃ_HỦY":
                            c.setForeground(DANGER_COLOR);
                            break;
                        default:
                            c.setForeground(new Color(52, 152, 219));
                    }
                } else if (column == 5) {
                    c.setForeground(new Color(46, 204, 113));
                }

                return c;
            }
        };

        // Style table
        tblInvoice.setFont(TABLE_FONT);
        tblInvoice.setRowHeight(35);
        tblInvoice.setSelectionBackground(new Color(52, 152, 219, 100));
        tblInvoice.setSelectionForeground(Color.BLACK);
        tblInvoice.setGridColor(new Color(221, 221, 221));
        tblInvoice.setShowGrid(true);

        // Style table header
        JTableHeader header = tblInvoice.getTableHeader();
        header.setBackground(TABLE_HEADER_COLOR);
        header.setForeground(Color.WHITE);
        header.setFont(HEADER_FONT);
        header.setReorderingAllowed(false);

        // Set column widths
        tblInvoice.getColumnModel().getColumn(0).setPreferredWidth(100);
        tblInvoice.getColumnModel().getColumn(1).setPreferredWidth(80);
        tblInvoice.getColumnModel().getColumn(2).setPreferredWidth(150);
        tblInvoice.getColumnModel().getColumn(3).setPreferredWidth(120);
        tblInvoice.getColumnModel().getColumn(4).setPreferredWidth(150);
        tblInvoice.getColumnModel().getColumn(5).setPreferredWidth(120);

        // Format currency column
        tblInvoice.getColumnModel().getColumn(5).setCellRenderer(new CurrencyCellRenderer());

        // Double click to view details
        tblInvoice.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                if (evt.getClickCount() == 2) {
                    openInvoiceDetail();
                }
            }
        });

        JScrollPane scroll = new JScrollPane(tblInvoice);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200), 1));
        scroll.getViewport().setBackground(Color.WHITE);

        tablePanel.add(scroll, BorderLayout.CENTER);

        return tablePanel;
    }

    private JPanel createStatsPanel() {
        JPanel statsPanel = new JPanel(new GridLayout(1, 4, 10, 0));
        statsPanel.setBackground(Color.WHITE);
        statsPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));

        // Total invoices card
        JPanel totalPanel = createStatCard("Tổng hóa đơn", "0", PRIMARY_COLOR);
        totalPanel.setName("totalCard");

        // Total revenue card
        JPanel revenuePanel = createStatCard("Tổng doanh thu", "0 VNĐ", SUCCESS_COLOR);
        revenuePanel.setName("revenueCard");

        // Pending invoices card
        JPanel pendingPanel = createStatCard("Chờ thanh toán", "0", WARNING_COLOR);
        pendingPanel.setName("pendingCard");

        // Today revenue card
        JPanel todayPanel = createStatCard("Hôm nay", "0 VNĐ", INFO_COLOR);
        todayPanel.setName("todayCard");

        statsPanel.add(totalPanel);
        statsPanel.add(revenuePanel);
        statsPanel.add(pendingPanel);
        statsPanel.add(todayPanel);

        return statsPanel;
    }

    private JPanel createStatCard(String title, String value, Color color) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(color);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(color.darker(), 1),
                BorderFactory.createEmptyBorder(10, 15, 10, 15)
        ));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(REGULAR_FONT);
        titleLabel.setForeground(Color.WHITE);

        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        valueLabel.setForeground(Color.WHITE);
        valueLabel.setHorizontalAlignment(SwingConstants.RIGHT);

        card.add(titleLabel, BorderLayout.WEST);
        card.add(valueLabel, BorderLayout.CENTER);

        return card;
    }

    private JPanel createActionPanel() {
        JPanel actionPanel = new JPanel(new BorderLayout(10, 10));
        actionPanel.setBackground(BACKGROUND_COLOR);
        actionPanel.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

        // Left: Info label
        JLabel infoLabel = new JLabel("Nhấn đúp vào hóa đơn để xem chi tiết");
        infoLabel.setFont(REGULAR_FONT);
        infoLabel.setForeground(new Color(100, 100, 100));

        // Right: Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonPanel.setBackground(BACKGROUND_COLOR);

        JButton btnTaoHoaDon = createStyledButton("Tạo hóa đơn", SUCCESS_COLOR);
        JButton btnQuanLyMon = createStyledButton("Quản lý món", INFO_COLOR);
        JButton btnThanhToan = createStyledButton("Thanh toán", SECONDARY_COLOR);
        JButton btnHuyHoaDon = createStyledButton("Hủy hóa đơn", WARNING_COLOR);
        JButton btnXoaHoaDon = createStyledButton("Xóa hóa đơn", DANGER_COLOR);

        Dimension btnSize = new Dimension(140, 40);
        btnTaoHoaDon.setPreferredSize(btnSize);
        btnQuanLyMon.setPreferredSize(btnSize);
        btnThanhToan.setPreferredSize(btnSize);
        btnHuyHoaDon.setPreferredSize(btnSize);
        btnXoaHoaDon.setPreferredSize(btnSize);

        buttonPanel.add(btnTaoHoaDon);
        buttonPanel.add(btnQuanLyMon);
        buttonPanel.add(btnThanhToan);
        buttonPanel.add(btnHuyHoaDon);
        buttonPanel.add(btnXoaHoaDon);

        actionPanel.add(infoLabel, BorderLayout.WEST);
        actionPanel.add(buttonPanel, BorderLayout.EAST);

        // Store references
        actionPanel.putClientProperty("btnTaoHoaDon", btnTaoHoaDon);
        actionPanel.putClientProperty("btnQuanLyMon", btnQuanLyMon);
        actionPanel.putClientProperty("btnThanhToan", btnThanhToan);
        actionPanel.putClientProperty("btnHuyHoaDon", btnHuyHoaDon);
        actionPanel.putClientProperty("btnXoaHoaDon", btnXoaHoaDon);

        return actionPanel;
    }

    private JButton createStyledButton(String text, Color bgColor) {
        JButton button = new JButton(text);
        button.setFont(BUTTON_FONT);
        button.setBackground(bgColor);
        button.setForeground(Color.WHITE);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(bgColor.darker(), 1),
                BorderFactory.createEmptyBorder(8, 15, 8, 15)
        ));
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Hover effect
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(bgColor.brighter());
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(bgColor);
            }
        });

        return button;
    }

    private JLabel createFormLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(REGULAR_FONT);
        label.setForeground(new Color(44, 62, 80));
        return label;
    }

    // ================= LOAD STAFF (PHỤC VỤ) =================
    private void loadStaffCombo() {
        cbStaff.removeAllItems();
        cbStaff.addItem(new Staff("", "Chọn nhân viên...", "", ""));

        for (Staff s : staffManager.getAll()) {
            if (s.getPosition().equalsIgnoreCase("Phục vụ")) {
                cbStaff.addItem(s);
            }
        }
    }

    // ================= LOAD TABLE =================
    private void loadInvoiceTable() {
        model.setRowCount(0);
        List<Invoice> list = invoiceManager.getAll();

        // Apply filters
        String tableFilter = txtFilterTable.getText().trim();
        String dateFilter = txtFilterDate.getText().trim();
        String statusFilter = (String) cbFilterStatus.getSelectedItem();

        double totalRevenue = 0;
        int pendingCount = 0;
        double todayRevenue = 0;

        for (Invoice i : list) {
            // Filter by table
            if (!tableFilter.isEmpty() && !String.valueOf(i.getTableId()).contains(tableFilter)) {
                continue;
            }

            // Filter by date
            if (!dateFilter.isEmpty() && i.getCreatedAt() != null) {
                String dateStr = i.getCreatedAt().format(DateTimeFormatter.ofPattern("dd/MM"));
                if (!dateStr.contains(dateFilter)) {
                    continue;
                }
            }

            // Filter by status
            if (!"Tất cả".equals(statusFilter) && !i.getStatus().toString().equals(statusFilter)) {
                continue;
            }

            // Calculate statistics
            totalRevenue += i.getTotal();
            if (i.getStatus() == InvoiceStatus.PROCESSING) {
                pendingCount++;
            }
            if (i.getCreatedAt() != null && i.getCreatedAt().toLocalDate().equals(java.time.LocalDate.now())) {
                todayRevenue += i.getTotal();
            }

            model.addRow(new Object[]{
                    i.getId(),
                    i.getTableId(),
                    i.getCreatedAt() != null ? i.getCreatedAt().format(dateFormat) : "",
                    i.getStatus(),
                    i.getStaffName() == null || i.getStaffName().isEmpty() ? "Chưa xác định" : i.getStaffName(),
                    i.getTotal()
            });
        }

        updateStatistics(list.size(), totalRevenue, pendingCount, todayRevenue);
    }

    private void openDishSelectionDialog(Invoice invoice) {
        // Simple dialog to select dish and quantity
        JDialog dialog = new JDialog(this, "Chọn món cho hóa đơn " + invoice.getId(), true);
        dialog.setSize(400, 300);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout(10, 10));

        // Panel chính
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        DefaultListModel<String> dishModel = new DefaultListModel<>();
        JList<String> dishList = new JList<>(dishModel);
        JScrollPane scrollPane = new JScrollPane(dishList);

        // Panel chọn số lượng
        JPanel quantityPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        quantityPanel.add(new JLabel("Số lượng:"));

        JSpinner quantitySpinner = new JSpinner(new SpinnerNumberModel(1, 1, 20, 1));
        quantityPanel.add(quantitySpinner);

        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnAdd = new JButton("Thêm món");
        JButton btnDone = new JButton("Hoàn tất");

        buttonPanel.add(btnAdd);
        buttonPanel.add(btnDone);

        // Thêm components
        mainPanel.add(new JLabel("Chọn món ăn:"), BorderLayout.NORTH);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        mainPanel.add(quantityPanel, BorderLayout.SOUTH);

        dialog.add(mainPanel, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);

        // Event handlers
        btnAdd.addActionListener(ev -> {
            String selectedDish = dishList.getSelectedValue();
            if (selectedDish == null) {
                JOptionPane.showMessageDialog(dialog, "Vui lòng chọn món ăn!");
                return;
            }

            int quantity = (int) quantitySpinner.getValue();

            // Parse dish info (trong thực tế cần lấy từ dishManager)
            String[] parts = selectedDish.split(" - ");
            String dishName = parts[0];
            double price = Double.parseDouble(parts[1].replaceAll("[^0-9]", ""));

            // Thêm vào hóa đơn (giả lập - cần dishId thật)
            invoiceManager.addDishToInvoice(invoice.getId(), "D001", dishName, quantity, price);

            JOptionPane.showMessageDialog(dialog,
                    "Đã thêm " + quantity + " " + dishName + " vào hóa đơn!");
        });

        btnDone.addActionListener(ev -> dialog.dispose());

        dialog.setVisible(true);
    }

    private void updateStatistics(int totalCount, double totalRevenue, int pendingCount, double todayRevenue) {
        JPanel statsPanel = (JPanel) ((JPanel) getContentPane().getComponent(1)).getComponent(2);

        for (Component card : statsPanel.getComponents()) {
            if (card instanceof JPanel) {
                String name = card.getName();
                JLabel valueLabel = (JLabel) ((BorderLayout) ((JPanel) card).getLayout()).getLayoutComponent(BorderLayout.CENTER);

                if ("totalCard".equals(name)) {
                    valueLabel.setText(String.valueOf(totalCount));
                } else if ("revenueCard".equals(name)) {
                    valueLabel.setText(currencyFormat.format(totalRevenue));
                } else if ("pendingCard".equals(name)) {
                    valueLabel.setText(String.valueOf(pendingCount));
                } else if ("todayCard".equals(name)) {
                    valueLabel.setText(currencyFormat.format(todayRevenue));
                }
            }
        }
    }

    // ================= PERMISSION =================
    private void applyRolePermission() {
        boolean isAdmin = currentUser.getRole() == Role.ADMIN;

        // Get buttons from action panel
        JPanel actionPanel = (JPanel) getContentPane().getComponent(2);
        JButton btnXoaHoaDon = (JButton) actionPanel.getClientProperty("btnXoaHoaDon");

        // Only admin can delete invoices
        btnXoaHoaDon.setEnabled(isAdmin);
        if (!isAdmin) {
            btnXoaHoaDon.setBackground(new Color(200, 200, 200));
            btnXoaHoaDon.setToolTipText("Chỉ Admin mới được xóa hóa đơn");
        }
    }

    private void openInvoiceDetail() {
        int row = tblInvoice.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this,
                    "Vui lòng chọn một hóa đơn để xem chi tiết!",
                    "Thông báo",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        String invoiceId = model.getValueAt(row, 0).toString();
        Invoice invoice = invoiceManager.findById(invoiceId);

        if (invoice == null) {
            JOptionPane.showMessageDialog(this,
                    "Không tìm thấy hóa đơn!",
                    "Lỗi",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Open detail frame
        InvoiceDetailFrame detailFrame = new InvoiceDetailFrame(invoice, invoiceManager);
        detailFrame.setVisible(true);

        // Refresh table when detail frame is closed
        detailFrame.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosed(java.awt.event.WindowEvent e) {
                loadInvoiceTable();
            }
        });
    }

    // ================= ACTION =================
    private void initAction() {
        // Get buttons from action panel
        JPanel actionPanel = (JPanel) getContentPane().getComponent(2);
        JButton btnTaoHoaDon = (JButton) actionPanel.getClientProperty("btnTaoHoaDon");
        JButton btnQuanLyMon = (JButton) actionPanel.getClientProperty("btnQuanLyMon");
        JButton btnThanhToan = (JButton) actionPanel.getClientProperty("btnThanhToan");
        JButton btnHuyHoaDon = (JButton) actionPanel.getClientProperty("btnHuyHoaDon");
        JButton btnXoaHoaDon = (JButton) actionPanel.getClientProperty("btnXoaHoaDon");

        // Create new invoice
        btnTaoHoaDon.addActionListener(e -> {
            try {
                // Simple dialog for basic info
                JPanel panel = new JPanel(new GridLayout(2, 2, 10, 10));
                panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

                panel.add(new JLabel("Số bàn:"));
                JTextField txtTable = new JTextField(10);
                panel.add(txtTable);

                panel.add(new JLabel("Giảm giá (VNĐ):"));
                JTextField txtDiscount = new JTextField("0");
                panel.add(txtDiscount);

                int result = JOptionPane.showConfirmDialog(this, panel,
                        "Tạo hóa đơn mới", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

                if (result == JOptionPane.OK_OPTION) {
                    String tableText = txtTable.getText().trim();
                    String discountText = txtDiscount.getText().trim();

                    if (tableText.isEmpty()) {
                        JOptionPane.showMessageDialog(this,
                                "Vui lòng nhập số bàn!",
                                "Lỗi", JOptionPane.ERROR_MESSAGE);
                        return;
                    }

                    double discount = 0;
                    if (!discountText.isEmpty()) {
                        discount = Double.parseDouble(discountText);
                    }

                    // Create invoice
                    String tableId = String.valueOf(Integer.parseInt(tableText));
                    Invoice newInvoice = invoiceManager.create(tableId, discount);

                    // Now open DishSelectionDialog to add dishes
                    openDishSelectionDialog(newInvoice);

                    // Reload table
                    loadInvoiceTable();

                    // Show success
                    JOptionPane.showMessageDialog(this,
                            "Đã tạo hóa đơn " + newInvoice.getId() + " thành công!",
                            "Thành công", JOptionPane.INFORMATION_MESSAGE);
                }

            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this,
                        "Số bàn phải là số nguyên hợp lệ!",
                        "Lỗi", JOptionPane.ERROR_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this,
                        "Lỗi: " + ex.getMessage(),
                        "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        });
        // Manage dishes
        btnQuanLyMon.addActionListener(e -> {
            // Note: This would open DishFrame in real application
            JOptionPane.showMessageDialog(this,
                    "Chuyển đến trang quản lý món ăn...",
                    "Thông tin",
                    JOptionPane.INFORMATION_MESSAGE);
        });

        // Pay invoice
        btnThanhToan.addActionListener(e -> {
            int row = tblInvoice.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this,
                        "Vui lòng chọn một hóa đơn để thanh toán!",
                        "Thông báo",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }

            String id = model.getValueAt(row, 0).toString();
            Staff staff = (Staff) cbStaff.getSelectedItem();

            if (staff == null || staff.getId().isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Vui lòng chọn nhân viên phục vụ!",
                        "Lỗi",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            try {
                invoiceManager.pay(id, staff.getId(), staff.getFullName());
                loadInvoiceTable();
                JOptionPane.showMessageDialog(this,
                        "Đã thanh toán hóa đơn " + id + " thành công!",
                        "Thành công",
                        JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this,
                        ex.getMessage(),
                        "Lỗi",
                        JOptionPane.ERROR_MESSAGE);
            }
        });

        // Cancel invoice
        btnHuyHoaDon.addActionListener(e -> {
            int row = tblInvoice.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this,
                        "Vui lòng chọn một hóa đơn để hủy!",
                        "Thông báo",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }

            String id = model.getValueAt(row, 0).toString();
            String status = model.getValueAt(row, 3).toString();

            if ("ĐÃ_THANH_TOÁN".equals(status)) {
                JOptionPane.showMessageDialog(this,
                        "Không thể hủy hóa đơn đã thanh toán!",
                        "Lỗi",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            int confirm = JOptionPane.showConfirmDialog(
                    this,
                    "Xác nhận hủy hóa đơn?\n" +
                            "Mã HD: " + id + "\n" +
                            "Sau khi hủy, không thể khôi phục!",
                    "Xác nhận hủy",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE
            );

            if (confirm == JOptionPane.YES_OPTION) {
                try {
                    invoiceManager.cancel(id);
                    loadInvoiceTable();
                    JOptionPane.showMessageDialog(this,
                            "Đã hủy hóa đơn " + id + " thành công!",
                            "Thành công",
                            JOptionPane.INFORMATION_MESSAGE);
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this,
                            ex.getMessage(),
                            "Lỗi",
                            JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        // Delete invoice (Admin only)
        btnXoaHoaDon.addActionListener(e -> {
            int row = tblInvoice.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this,
                        "Vui lòng chọn một hóa đơn để xóa!",
                        "Thông báo",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }

            String invoiceId = model.getValueAt(row, 0).toString();
            String table = model.getValueAt(row, 1).toString();
            String total = model.getValueAt(row, 5).toString();

            int confirm = JOptionPane.showConfirmDialog(
                    this,
                    "Bạn có chắc chắn muốn xóa hóa đơn này?\n\n" +
                            "Mã HD: " + invoiceId + "\n" +
                            "Bàn: " + table + "\n" +
                            "Tổng tiền: " + total + "\n\n" +
                            "Hành động này không thể hoàn tác!",
                    "Xác nhận xóa",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE
            );

            if (confirm == JOptionPane.YES_OPTION) {
                try {
                    invoiceManager.delete(invoiceId);
                    loadInvoiceTable();
                    JOptionPane.showMessageDialog(this,
                            "Đã xóa hóa đơn " + invoiceId + " thành công!",
                            "Thành công",
                            JOptionPane.INFORMATION_MESSAGE);
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this,
                            ex.getMessage(),
                            "Lỗi",
                            JOptionPane.ERROR_MESSAGE);
                }
            }
        });
    }

    /* ================= CUSTOM RENDERER ================= */

    private class CurrencyCellRenderer extends javax.swing.table.DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                                                       boolean isSelected, boolean hasFocus, int row, int column) {
            JLabel label = (JLabel) super.getTableCellRendererComponent(
                    table, value, isSelected, hasFocus, row, column);

            label.setHorizontalAlignment(SwingConstants.RIGHT);

            if (value instanceof Number) {
                label.setText(currencyFormat.format(((Number) value).doubleValue()));
            }

            return label;
        }
    }
}