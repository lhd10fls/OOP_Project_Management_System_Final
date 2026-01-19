package app.ui;

import app.model.Invoice;
import app.service.InvoiceManager;
import app.service.StatisticsService;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.List;

public class StatisticFrame extends JFrame {

    private final StatisticsService statisticsService;
    private final InvoiceManager invoiceManager;

    private JComboBox<String> cbReportType;
    private JSpinner dateSpinner;
    private JButton btnToday;
    private JButton btnViewReport;
    private JButton btnRefresh;
    private JButton btnPrint;
    private JButton btnExportExcel;

    // Labels for statistics
    private JLabel lblTotalRevenue;
    private JLabel lblTotalInvoices;
    private JLabel lblAvgPerInvoice;

    // Table
    private JTable invoiceTable;
    private DefaultTableModel tableModel;

    private final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private final DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("dd/MM HH:mm");

    public StatisticFrame(InvoiceManager invoiceManager) {
        this.invoiceManager = invoiceManager;
        this.statisticsService = new StatisticsService(invoiceManager);
        initUI();
        loadTodayReport();
    }

    private void initUI() {
        setTitle("📊 Báo cáo thống kê");
        setSize(1200, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(new Color(248, 249, 250));

        // ===== HEADER PANEL =====
        JPanel headerPanel = createHeaderPanel();
        add(headerPanel, BorderLayout.NORTH);

        // ===== MAIN CONTENT PANEL =====
        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBackground(new Color(248, 249, 250));
        mainPanel.setBorder(new EmptyBorder(15, 15, 15, 15));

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

        // ===== BUTTON PANEL =====
        JPanel buttonPanel = createButtonPanel();
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private JPanel createHeaderPanel() {
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(41, 128, 185));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(15, 25, 15, 25));

        JLabel title = new JLabel("📈 BÁO CÁO DOANH THU HỆ THỐNG");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel("Thống kê chi tiết hóa đơn và doanh thu");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitle.setForeground(new Color(236, 240, 241));

        JPanel titlePanel = new JPanel(new BorderLayout());
        titlePanel.setOpaque(false);
        titlePanel.add(title, BorderLayout.NORTH);
        titlePanel.add(subtitle, BorderLayout.CENTER);

        headerPanel.add(titlePanel, BorderLayout.WEST);
        return headerPanel;
    }

    private JPanel createFilterPanel() {
        JPanel filterPanel = new JPanel(new GridBagLayout());
        filterPanel.setBackground(Color.WHITE);
        filterPanel.setBorder(BorderFactory.createCompoundBorder(
                new TitledBorder(
                        new LineBorder(new Color(200, 200, 200), 1),
                        "Loại báo cáo",
                        TitledBorder.LEFT,
                        TitledBorder.TOP,
                        new Font("Segoe UI", Font.BOLD, 12),
                        new Color(70, 130, 180)
                ),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Loại báo cáo
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.2;
        JLabel lblReportType = new JLabel("Loại báo cáo:");
        lblReportType.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        filterPanel.add(lblReportType, gbc);

        gbc.gridx = 1; gbc.weightx = 0.3;
        cbReportType = new JComboBox<>(new String[]{"Theo ngày", "Theo tháng", "Theo năm", "Tùy chỉnh"});
        cbReportType.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        filterPanel.add(cbReportType, gbc);

        // Ngày báo cáo
        gbc.gridx = 2; gbc.weightx = 0.2;
        JLabel lblReportDate = new JLabel("Ngày báo cáo:");
        lblReportDate.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        filterPanel.add(lblReportDate, gbc);

        gbc.gridx = 3; gbc.weightx = 0.3;
        dateSpinner = new JSpinner(new SpinnerDateModel());
        JSpinner.DateEditor dateEditor = new JSpinner.DateEditor(dateSpinner, "dd/MM/yyyy");
        dateSpinner.setEditor(dateEditor);
        dateSpinner.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        dateSpinner.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
        filterPanel.add(dateSpinner, gbc);

        // Button panel
        gbc.gridx = 0; gbc.gridy = 1; gbc.gridwidth = 4;
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        buttonPanel.setBackground(Color.WHITE);

        btnToday = createStyledButton("Hôm nay", new Color(46, 204, 113));
        btnToday.setPreferredSize(new Dimension(100, 35));

        btnViewReport = createStyledButton("Xem báo cáo", new Color(52, 152, 219));
        btnViewReport.setPreferredSize(new Dimension(120, 35));

        buttonPanel.add(btnToday);
        buttonPanel.add(btnViewReport);
        buttonPanel.add(new JLabel("          ")); // Spacer

        // Checkbox hiển thị tất cả
        JCheckBox chkAllInvoices = new JCheckBox("Hiển thị tất cả hóa đơn");
        chkAllInvoices.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        chkAllInvoices.setSelected(true);
        buttonPanel.add(chkAllInvoices);

        filterPanel.add(buttonPanel, gbc);

        // Add listeners
        btnToday.addActionListener(e -> loadTodayReport());
        btnViewReport.addActionListener(e -> loadReportByDate());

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
                        new Font("Segoe UI", Font.BOLD, 12),
                        new Color(41, 128, 185)
                ),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));

        // Create table model
        String[] columns = {"STT", "Mã HD", "Bàn", "Nhân viên", "Số món", "Tổng tiền",
                "Giảm giá", "Thành tiền", "Trạng thái", "Thời gian"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
            @Override
            public Class<?> getColumnClass(int columnIndex) {
                return columnIndex >= 5 && columnIndex <= 7 ? Double.class : String.class;
            }
        };

        // Create table
        invoiceTable = new JTable(tableModel) {
            @Override
            public Component prepareRenderer(javax.swing.table.TableCellRenderer renderer,
                                             int row, int column) {
                Component c = super.prepareRenderer(renderer, row, column);
                if (!isRowSelected(row)) {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : new Color(248, 249, 250));
                }

                // Color for status column
                if (column == 8) {
                    String status = getValueAt(row, 8).toString();
                    if (status.contains("Đã thanh toán")) {
                        c.setForeground(new Color(46, 204, 113));
                    } else if (status.contains("Đã hủy")) {
                        c.setForeground(new Color(231, 76, 60));
                    } else {
                        c.setForeground(new Color(241, 196, 15));
                    }
                }

                return c;
            }
        };

        // Style table
        invoiceTable.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        invoiceTable.setRowHeight(35);
        invoiceTable.setSelectionBackground(new Color(52, 152, 219, 100));
        invoiceTable.setSelectionForeground(Color.BLACK);
        invoiceTable.setGridColor(new Color(221, 221, 221));
        invoiceTable.setShowGrid(true);

        // Style table header
        JTableHeader header = invoiceTable.getTableHeader();
        header.setBackground(new Color(52, 73, 94));
        header.setForeground(Color.WHITE);
        header.setFont(new Font("Segoe UI Semibold", Font.BOLD, 13));
        header.setReorderingAllowed(false);

        // Set column widths
        invoiceTable.getColumnModel().getColumn(0).setPreferredWidth(50);  // STT
        invoiceTable.getColumnModel().getColumn(1).setPreferredWidth(120); // Mã HD
        invoiceTable.getColumnModel().getColumn(2).setPreferredWidth(60);  // Bàn
        invoiceTable.getColumnModel().getColumn(3).setPreferredWidth(100); // Nhân viên
        invoiceTable.getColumnModel().getColumn(4).setPreferredWidth(70);  // Số món
        invoiceTable.getColumnModel().getColumn(5).setPreferredWidth(100); // Tổng tiền
        invoiceTable.getColumnModel().getColumn(6).setPreferredWidth(90);  // Giảm giá
        invoiceTable.getColumnModel().getColumn(7).setPreferredWidth(110); // Thành tiền
        invoiceTable.getColumnModel().getColumn(8).setPreferredWidth(120); // Trạng thái
        invoiceTable.getColumnModel().getColumn(9).setPreferredWidth(100); // Thời gian

        // Format currency columns
        for (int i = 5; i <= 7; i++) {
            invoiceTable.getColumnModel().getColumn(i).setCellRenderer(new CurrencyCellRenderer());
        }

        JScrollPane scrollPane = new JScrollPane(invoiceTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200), 1));
        scrollPane.getViewport().setBackground(Color.WHITE);

        tablePanel.add(scrollPane, BorderLayout.CENTER);
        return tablePanel;
    }

    private JPanel createStatsPanel() {
        JPanel statsPanel = new JPanel(new BorderLayout(10, 10));
        statsPanel.setBackground(Color.WHITE);
        statsPanel.setBorder(new EmptyBorder(15, 0, 0, 0));

        // Total revenue panel
        JPanel totalRevenuePanel = new JPanel(new BorderLayout());
        totalRevenuePanel.setBackground(new Color(46, 204, 113));
        totalRevenuePanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(33, 136, 56), 1),
                BorderFactory.createEmptyBorder(15, 20, 15, 20)
        ));

        JLabel totalTitle = new JLabel("Tổng doanh thu:");
        totalTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        totalTitle.setForeground(Color.WHITE);

        lblTotalRevenue = new JLabel("0 ₫");
        lblTotalRevenue.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblTotalRevenue.setForeground(Color.WHITE);
        lblTotalRevenue.setHorizontalAlignment(SwingConstants.RIGHT);

        totalRevenuePanel.add(totalTitle, BorderLayout.WEST);
        totalRevenuePanel.add(lblTotalRevenue, BorderLayout.CENTER);

        // Details panel
        JPanel detailsPanel = new JPanel(new GridLayout(1, 2, 20, 0));
        detailsPanel.setBackground(Color.WHITE);
        detailsPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));

        // Left details
        JPanel leftPanel = new JPanel(new GridLayout(2, 1, 0, 5));
        leftPanel.setBackground(Color.WHITE);

        JLabel lblInvoices = new JLabel("Số hóa đơn đã TT:");
        lblInvoices.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        lblTotalInvoices = new JLabel("0");
        lblTotalInvoices.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblTotalInvoices.setForeground(new Color(41, 128, 185));

        leftPanel.add(lblInvoices);
        leftPanel.add(lblTotalInvoices);

        // Right details
        JPanel rightPanel = new JPanel(new GridLayout(2, 1, 0, 5));
        rightPanel.setBackground(Color.WHITE);

        JLabel lblAvg = new JLabel("Trung bình/hóa đơn:");
        lblAvg.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        lblAvgPerInvoice = new JLabel("0 ₫");
        lblAvgPerInvoice.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblAvgPerInvoice.setForeground(new Color(46, 204, 113));

        rightPanel.add(lblAvg);
        rightPanel.add(lblAvgPerInvoice);

        detailsPanel.add(leftPanel);
        detailsPanel.add(rightPanel);

        statsPanel.add(totalRevenuePanel, BorderLayout.NORTH);
        statsPanel.add(detailsPanel, BorderLayout.CENTER);
        return statsPanel;
    }

    private JPanel createButtonPanel() {
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 15));
        buttonPanel.setBackground(new Color(248, 249, 250));
        buttonPanel.setBorder(new EmptyBorder(5, 0, 5, 0));

        btnRefresh = createStyledButton("🔄 Làm mới", new Color(52, 152, 219));
        btnPrint = createStyledButton("🖨️ In báo cáo", new Color(155, 89, 182));
        btnExportExcel = createStyledButton("📊 Xuất Excel", new Color(46, 204, 113));

        JButton btnClose = createStyledButton("✖️ Đóng", new Color(231, 76, 60));

        Dimension btnSize = new Dimension(150, 40);
        btnRefresh.setPreferredSize(btnSize);
        btnPrint.setPreferredSize(btnSize);
        btnExportExcel.setPreferredSize(btnSize);
        btnClose.setPreferredSize(btnSize);

        buttonPanel.add(btnRefresh);
        buttonPanel.add(btnPrint);
        buttonPanel.add(btnExportExcel);
        buttonPanel.add(btnClose);

        // Add listeners
        btnRefresh.addActionListener(e -> loadReportByDate());
        btnPrint.addActionListener(e -> printReport());
        btnExportExcel.addActionListener(e -> exportToExcel());
        btnClose.addActionListener(e -> dispose());

        return buttonPanel;
    }

    private JButton createStyledButton(String text, Color bgColor) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI Semibold", Font.PLAIN, 13));
        button.setBackground(bgColor);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(bgColor.darker(), 1),
                BorderFactory.createEmptyBorder(10, 20, 10, 20)
        ));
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

    private void loadTodayReport() {
        // Set spinner to today
        dateSpinner.setValue(new Date());
        loadReportByDate();
    }

    private void loadReportByDate() {
        try {
            Date selectedDate = (Date) dateSpinner.getValue();
            LocalDate localDate = new java.sql.Date(selectedDate.getTime()).toLocalDate();

            // Get invoices for the selected date
            List<Invoice> invoices = invoiceManager.getAll();

            // Filter by date and calculate statistics
            tableModel.setRowCount(0);

            int stt = 1;
            int totalInvoices = 0;
            double totalRevenue = 0;
            double totalDiscount = 0;

            for (Invoice invoice : invoices) {
                if (invoice.getCreatedAt().toLocalDate().equals(localDate)) {
                    // Calculate invoice totals
                    double invoiceTotal = invoice.getItems().stream()
                            .mapToDouble(item -> item.getQuantity() * item.getUnitPrice())
                            .sum();
                    double discount = invoice.getDiscount();
                    double finalAmount = invoiceTotal - discount;

                    // Add to table
                    tableModel.addRow(new Object[]{
                            stt++,
                            invoice.getId(),
                            "Bàn " + invoice.getTableId(),
                            invoice.getStaffName() != null ? invoice.getStaffName() : "N/A",
                            invoice.getItems().size(),
                            invoiceTotal,
                            discount,
                            finalAmount,
                            getStatusText(invoice.getStatus().toString()),
                            invoice.getCreatedAt().format(dateTimeFormatter)
                    });

                    totalInvoices++;
                    totalRevenue += finalAmount;
                    totalDiscount += discount;
                }
            }

            // Update statistics
            updateStatistics(totalInvoices, totalRevenue, totalDiscount);

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Lỗi khi tải báo cáo: " + ex.getMessage(),
                    "Lỗi",
                    JOptionPane.ERROR_MESSAGE);
            ex.printStackTrace();
        }
    }

    private String getStatusText(String status) {
        switch (status.toUpperCase()) {
            case "PAID":
                return "Đã thanh toán";
            case "PROCESSING":
                return "Đang xử lý";
            case "CANCELLED":
                return "Đã hủy";
            default:
                return status;
        }
    }

    private void updateStatistics(int totalInvoices, double totalRevenue, double totalDiscount) {
        // Format total revenue
        lblTotalRevenue.setText(String.format("%,.0f ₫", totalRevenue));
        lblTotalInvoices.setText(String.valueOf(totalInvoices));

        // Calculate average per invoice
        double avgPerInvoice = totalInvoices > 0 ? totalRevenue / totalInvoices : 0;
        lblAvgPerInvoice.setText(String.format("%,.0f ₫", avgPerInvoice));
    }

    private void printReport() {
        JOptionPane.showMessageDialog(this,
                "Tính năng in báo cáo đang được phát triển!",
                "Thông báo",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private void exportToExcel() {
        JOptionPane.showMessageDialog(this,
                "Tính năng xuất Excel đang được phát triển!",
                "Thông báo",
                JOptionPane.INFORMATION_MESSAGE);
    }

    // Currency cell renderer
    private class CurrencyCellRenderer extends javax.swing.table.DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                                                       boolean isSelected, boolean hasFocus, int row, int column) {
            JLabel label = (JLabel) super.getTableCellRendererComponent(
                    table, value, isSelected, hasFocus, row, column);

            label.setHorizontalAlignment(SwingConstants.RIGHT);

            if (value instanceof Number) {
                double amount = ((Number) value).doubleValue();
                label.setText(String.format("%,.0f ₫", amount));
            }

            return label;
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            // For testing only
            StatisticFrame frame = new StatisticFrame(null);
            frame.setVisible(true);
        });
    }
}