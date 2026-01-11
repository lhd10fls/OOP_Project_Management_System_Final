package app.ui;

import app.model.DailyStatistic;
import app.service.InvoiceManager;
import app.service.StatisticsService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.time.LocalDate;
import java.util.Date;

public class StatisticFrame extends JFrame {

    private final StatisticsService statisticsService;

    private JSpinner dateSpinner;
    private JLabel lblTotalInvoice;
    private JLabel lblPaidInvoice;
    private JLabel lblCancelledInvoice;
    private JLabel lblRevenue;
    private JButton btnStatistic;

    // ===== CONSTRUCTOR DUY NHẤT =====
    public StatisticFrame(InvoiceManager invoiceManager) {
        this.statisticsService = new StatisticsService(invoiceManager);
        initUI();
    }

    // ===== UI =====
    private void initUI() {
        setTitle("📊 Thống kê doanh thu theo ngày");
        setSize(450, 380); // Tăng chiều cao một chút
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        // Set icon cho frame (nếu có)
        try {
            setIconImage(Toolkit.getDefaultToolkit().getImage("src/app/ui/icon.png"));
        } catch (Exception e) {
            // Bỏ qua nếu không có icon
        }

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(new EmptyBorder(15, 15, 15, 15));
        mainPanel.setBackground(new Color(245, 245, 245));

        // ===== PANEL INPUT =====
        JPanel inputPanel = new JPanel(new GridLayout(2, 2, 10, 15));
        inputPanel.setBorder(new TitledBorder(
                BorderFactory.createLineBorder(new Color(70, 130, 180), 1),
                "Chọn ngày thống kê",
                TitledBorder.LEFT,
                TitledBorder.TOP,
                new Font("Segoe UI", Font.BOLD, 12),
                new Color(70, 130, 180)
        ));
        inputPanel.setBackground(Color.WHITE);
        inputPanel.setPreferredSize(new Dimension(400, 100));

        JLabel dateLabel = new JLabel("📅 Ngày:");
        dateLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        inputPanel.add(dateLabel);

        dateSpinner = new JSpinner(new SpinnerDateModel());
        JSpinner.DateEditor dateEditor = new JSpinner.DateEditor(dateSpinner, "dd/MM/yyyy");
        dateSpinner.setEditor(dateEditor);
        dateSpinner.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        dateSpinner.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                BorderFactory.createEmptyBorder(5, 8, 5, 8)
        ));
        inputPanel.add(dateSpinner);

        inputPanel.add(new JLabel("")); // Empty cell

        btnStatistic = new JButton("🔍 Thống kê");
        btnStatistic.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnStatistic.setBackground(new Color(70, 130, 180));
        btnStatistic.setForeground(Color.WHITE);
        btnStatistic.setFocusPainted(false);
        btnStatistic.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(50, 110, 160)),
                BorderFactory.createEmptyBorder(8, 20, 8, 20)
        ));
        btnStatistic.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Hiệu ứng hover cho button
        btnStatistic.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btnStatistic.setBackground(new Color(60, 120, 170));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btnStatistic.setBackground(new Color(70, 130, 180));
            }
        });
        inputPanel.add(btnStatistic);

        mainPanel.add(inputPanel, BorderLayout.NORTH);

        // ===== PANEL OUTPUT =====
        JPanel outputPanel = new JPanel(new GridLayout(4, 2, 10, 12));
        outputPanel.setBorder(new TitledBorder(
                BorderFactory.createLineBorder(new Color(60, 179, 113), 1),
                "Kết quả thống kê",
                TitledBorder.LEFT,
                TitledBorder.TOP,
                new Font("Segoe UI", Font.BOLD, 12),
                new Color(60, 179, 113)
        ));
        outputPanel.setBackground(Color.WHITE);
        outputPanel.setBorder(BorderFactory.createCompoundBorder(
                outputPanel.getBorder(),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));

        // Style chung cho các label tiêu đề
        Font labelFont = new Font("Segoe UI", Font.PLAIN, 13);
        Font valueFont = new Font("Segoe UI", Font.BOLD, 13);

        // Tổng số hóa đơn
        JLabel totalLabel = new JLabel("📄 Tổng số hóa đơn:");
        totalLabel.setFont(labelFont);
        outputPanel.add(totalLabel);

        lblTotalInvoice = new JLabel("-", SwingConstants.RIGHT);
        lblTotalInvoice.setFont(valueFont);
        lblTotalInvoice.setForeground(new Color(30, 30, 30));
        outputPanel.add(lblTotalInvoice);

        // Hóa đơn đã thanh toán
        JLabel paidLabel = new JLabel("✅ Hóa đơn đã thanh toán:");
        paidLabel.setFont(labelFont);
        outputPanel.add(paidLabel);

        lblPaidInvoice = new JLabel("-", SwingConstants.RIGHT);
        lblPaidInvoice.setFont(valueFont);
        lblPaidInvoice.setForeground(new Color(34, 139, 34));
        outputPanel.add(lblPaidInvoice);

        // Hóa đơn đã hủy
        JLabel cancelledLabel = new JLabel("❌ Hóa đơn đã hủy:");
        cancelledLabel.setFont(labelFont);
        outputPanel.add(cancelledLabel);

        lblCancelledInvoice = new JLabel("-", SwingConstants.RIGHT);
        lblCancelledInvoice.setFont(valueFont);
        lblCancelledInvoice.setForeground(new Color(220, 20, 60));
        outputPanel.add(lblCancelledInvoice);

        // Tổng doanh thu
        JLabel revenueLabel = new JLabel("💰 Tổng doanh thu:");
        revenueLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        outputPanel.add(revenueLabel);

        lblRevenue = new JLabel("-", SwingConstants.RIGHT);
        lblRevenue.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblRevenue.setForeground(new Color(0, 100, 0));
        outputPanel.add(lblRevenue);

        mainPanel.add(outputPanel, BorderLayout.CENTER);

        // ===== FOOTER PANEL =====
        JPanel footerPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        footerPanel.setBackground(new Color(245, 245, 245));

        JButton btnClose = new JButton("Đóng");
        btnClose.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        btnClose.addActionListener(e -> dispose());
        btnClose.setCursor(new Cursor(Cursor.HAND_CURSOR));
        footerPanel.add(btnClose);

        mainPanel.add(footerPanel, BorderLayout.SOUTH);

        add(mainPanel);

        // ===== ACTION LISTENER =====
        btnStatistic.addActionListener(e -> handleStatistic());

        // Enter key để thống kê
        dateSpinner.addChangeListener(e -> {
            // Có thể thêm tính năng tự động thống kê khi thay đổi ngày
        });
    }

    // ===== LOGIC THỐNG KÊ =====
    private void handleStatistic() {
        Date selectedDate = (Date) dateSpinner.getValue();
        LocalDate localDate = new java.sql.Date(selectedDate.getTime()).toLocalDate();

        DailyStatistic stat = statisticsService.statisticByDate(localDate);

        // Hiệu ứng loading
        btnStatistic.setText("⏳ Đang xử lý...");
        btnStatistic.setEnabled(false);

        // Giả lập delay nhẹ cho hiệu ứng
        Timer timer = new Timer(300, e -> {
            lblTotalInvoice.setText(String.valueOf(stat.getTotalInvoices()));
            lblPaidInvoice.setText(String.valueOf(stat.getPaidInvoices()));
            lblCancelledInvoice.setText(String.valueOf(stat.getCancelledInvoices()));
            lblRevenue.setText(String.format("%,.0f ₫", stat.getRevenue()));

            btnStatistic.setText("🔍 Thống kê");
            btnStatistic.setEnabled(true);
        });
        timer.setRepeats(false);
        timer.start();
    }
}