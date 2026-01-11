package app.ui;

import app.model.TableEntity;
import app.model.enums.TableStatus;
import app.model.user.User;
import app.service.TableManager;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;

public class TableFrame extends JFrame {
    private final TableManager tableManager;
    private DefaultTableModel model;
    private JTable table;

    // Colors
    private final Color PRIMARY_COLOR = new Color(52, 152, 219);
    private final Color SECONDARY_COLOR = new Color(41, 128, 185);
    private final Color BACKGROUND_COLOR = new Color(245, 245, 245);
    private final Color TABLE_HEADER_COLOR = new Color(52, 73, 94);
    private final Color SUCCESS_COLOR = new Color(46, 204, 113);
    private final Color WARNING_COLOR = new Color(241, 196, 15);
    private final Color DANGER_COLOR = new Color(231, 76, 60);

    // Fonts
    private final Font TITLE_FONT = new Font("Segoe UI", Font.BOLD, 24);
    private final Font HEADER_FONT = new Font("Segoe UI Semibold", Font.BOLD, 14);
    private final Font REGULAR_FONT = new Font("Segoe UI", Font.PLAIN, 13);
    private final Font BUTTON_FONT = new Font("Segoe UI Semibold", Font.PLAIN, 13);
    private final Font TABLE_FONT = new Font("Segoe UI", Font.PLAIN, 12);

    public TableFrame(TableManager tableManager, User user) {
        this.tableManager = tableManager;

        setTitle("Quản lý Bàn");
        setSize(800, 500);
        setLocationRelativeTo(null);
        getContentPane().setBackground(BACKGROUND_COLOR);

        initUI();
        refresh();
    }

    private void initUI() {
        setLayout(new BorderLayout(10, 10));

        // ===== TITLE PANEL =====
        JPanel titlePanel = createTitlePanel();
        add(titlePanel, BorderLayout.NORTH);

        // ===== MAIN CONTENT PANEL =====
        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBackground(BACKGROUND_COLOR);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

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
    }

    private JPanel createTitlePanel() {
        JPanel titlePanel = new JPanel(new BorderLayout());
        titlePanel.setBackground(PRIMARY_COLOR);
        titlePanel.setBorder(BorderFactory.createEmptyBorder(15, 25, 15, 25));

        JLabel title = new JLabel("QUẢN LÝ BÀN ĂN");
        title.setFont(TITLE_FONT);
        title.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel("Quản lý thông tin và trạng thái các bàn trong nhà hàng");
        subtitle.setFont(REGULAR_FONT);
        subtitle.setForeground(new Color(236, 240, 241));

        titlePanel.add(title, BorderLayout.CENTER);
        titlePanel.add(subtitle, BorderLayout.SOUTH);

        return titlePanel;
    }

    private JPanel createTablePanel() {
        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBackground(Color.WHITE);
        tablePanel.setBorder(BorderFactory.createCompoundBorder(
                new TitledBorder(
                        new LineBorder(new Color(200, 200, 200), 1),
                        "Danh sách bàn",
                        TitledBorder.LEFT,
                        TitledBorder.TOP,
                        HEADER_FONT,
                        PRIMARY_COLOR
                ),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));

        // Create table model
        model = new DefaultTableModel(
                new String[]{"ID", "Số chỗ", "Trạng thái"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
            @Override
            public Class<?> getColumnClass(int columnIndex) {
                return columnIndex == 1 ? Integer.class : String.class;
            }
        };

        // Create table
        table = new JTable(model) {
            @Override
            public Component prepareRenderer(javax.swing.table.TableCellRenderer renderer, int row, int column) {
                Component c = super.prepareRenderer(renderer, row, column);
                if (!isRowSelected(row)) {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : new Color(248, 249, 250));
                }

                // Color based on status
                if (column == 2) {
                    String status = getValueAt(row, 2).toString();
                    switch (status) {
                        case "AVAILABLE":
                            c.setForeground(SUCCESS_COLOR);
                            break;
                        case "OCCUPIED":
                            c.setForeground(WARNING_COLOR);
                            break;
                        case "RESERVED":
                            c.setForeground(new Color(155, 89, 182));
                            break;
                        case "CLEANING":
                            c.setForeground(DANGER_COLOR);
                            break;
                        default:
                            c.setForeground(Color.BLACK);
                    }
                }

                return c;
            }
        };

        // Style table
        table.setFont(TABLE_FONT);
        table.setRowHeight(35);
        table.setSelectionBackground(new Color(52, 152, 219, 100));
        table.setSelectionForeground(Color.BLACK);
        table.setGridColor(new Color(221, 221, 221));
        table.setShowGrid(true);

        // Style table header
        JTableHeader header = table.getTableHeader();
        header.setBackground(TABLE_HEADER_COLOR);
        header.setForeground(Color.WHITE);
        header.setFont(HEADER_FONT);
        header.setReorderingAllowed(false);

        // Set column widths
        table.getColumnModel().getColumn(0).setPreferredWidth(100);
        table.getColumnModel().getColumn(1).setPreferredWidth(100);
        table.getColumnModel().getColumn(2).setPreferredWidth(150);

        // Format status column
        table.getColumnModel().getColumn(2).setCellRenderer(new StatusCellRenderer());

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200), 1));
        scroll.getViewport().setBackground(Color.WHITE);

        tablePanel.add(scroll, BorderLayout.CENTER);

        return tablePanel;
    }

    private JPanel createStatsPanel() {
        JPanel statsPanel = new JPanel(new GridLayout(1, 3, 10, 0));
        statsPanel.setBackground(Color.WHITE);
        statsPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));

        // Total tables card
        JPanel totalPanel = createStatCard("Tổng số bàn", "0", PRIMARY_COLOR);
        totalPanel.setName("totalCard");

        // Available tables card
        JPanel availablePanel = createStatCard("Bàn trống", "0", SUCCESS_COLOR);
        availablePanel.setName("availableCard");

        // Occupied tables card
        JPanel occupiedPanel = createStatCard("Bàn đang dùng", "0", WARNING_COLOR);
        occupiedPanel.setName("occupiedCard");

        statsPanel.add(totalPanel);
        statsPanel.add(availablePanel);
        statsPanel.add(occupiedPanel);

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
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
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
        JLabel infoLabel = new JLabel("Chọn một bàn để thực hiện thao tác");
        infoLabel.setFont(REGULAR_FONT);
        infoLabel.setForeground(new Color(100, 100, 100));

        // Right: Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonPanel.setBackground(BACKGROUND_COLOR);

        JButton btnAdd = createStyledButton("Thêm bàn mới", SUCCESS_COLOR);
        JButton btnSet = createStyledButton("Đổi trạng thái", WARNING_COLOR);
        JButton btnDel = createStyledButton("Xóa bàn", DANGER_COLOR);

        Dimension btnSize = new Dimension(140, 40);
        btnAdd.setPreferredSize(btnSize);
        btnSet.setPreferredSize(btnSize);
        btnDel.setPreferredSize(btnSize);

        buttonPanel.add(btnAdd);
        buttonPanel.add(btnSet);
        buttonPanel.add(btnDel);

        actionPanel.add(infoLabel, BorderLayout.WEST);
        actionPanel.add(buttonPanel, BorderLayout.EAST);

        // Add event listeners
        btnAdd.addActionListener(e -> handleAddTable());
        btnDel.addActionListener(e -> handleDeleteTable());
        btnSet.addActionListener(e -> handleChangeStatus());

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

    private void refresh() {
        model.setRowCount(0);
        for (TableEntity t : tableManager.getAll()) {
            model.addRow(new Object[]{t.getId(), t.getSeats(), t.getStatus()});
        }
        updateStatistics();
    }

    private void updateStatistics() {
        var allTables = tableManager.getAll();

        // Calculate statistics
        int totalTables = allTables.size();
        int availableTables = (int) allTables.stream()
                .filter(t -> t.getStatus() == TableStatus.EMPTY)
                .count();
        int occupiedTables = (int) allTables.stream()
                .filter(t -> t.getStatus() == TableStatus.RESERVED)
                .count();

        // Update stat cards
        JPanel statsPanel = (JPanel) ((JPanel) getContentPane().getComponent(1)).getComponent(1);

        for (Component card : statsPanel.getComponents()) {
            if (card instanceof JPanel) {
                String name = card.getName();
                JLabel valueLabel = (JLabel) ((BorderLayout) ((JPanel) card).getLayout()).getLayoutComponent(BorderLayout.CENTER);

                if ("totalCard".equals(name)) {
                    valueLabel.setText(String.valueOf(totalTables));
                } else if ("availableCard".equals(name)) {
                    valueLabel.setText(String.valueOf(availableTables));
                } else if ("occupiedCard".equals(name)) {
                    valueLabel.setText(String.valueOf(occupiedTables));
                }
            }
        }
    }

    /* ================= ACTION HANDLERS ================= */

    private void handleAddTable() {
        // Create dialog for adding table
        JDialog dialog = new JDialog(this, "Thêm bàn mới", true);
        dialog.setLayout(new BorderLayout());
        dialog.getContentPane().setBackground(Color.WHITE);

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(PRIMARY_COLOR);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        JLabel title = new JLabel("THÊM BÀN MỚI");
        title.setFont(HEADER_FONT);
        title.setForeground(Color.WHITE);
        headerPanel.add(title, BorderLayout.CENTER);

        dialog.add(headerPanel, BorderLayout.NORTH);

        // Form panel
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 15, 5);

        JTextField tfId = createStyledTextField();
        JTextField tfSeats = createStyledTextField();
        JComboBox<TableStatus> cbStatus = new JComboBox<>(TableStatus.values());

        // Style combo box
        cbStatus.setFont(REGULAR_FONT);
        cbStatus.setBackground(Color.WHITE);
        cbStatus.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));

        // Add components
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.3;
        formPanel.add(createFormLabel("ID bàn:"), gbc);

        gbc.gridx = 1; gbc.weightx = 0.7;
        formPanel.add(tfId, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(createFormLabel("Số chỗ:"), gbc);

        gbc.gridx = 1;
        formPanel.add(tfSeats, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        formPanel.add(createFormLabel("Trạng thái:"), gbc);

        gbc.gridx = 1;
        formPanel.add(cbStatus, gbc);

        dialog.add(formPanel, BorderLayout.CENTER);

        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        buttonPanel.setBackground(Color.WHITE);
        buttonPanel.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(200, 200, 200)));

        JButton btnOK = createStyledButton("Thêm", SUCCESS_COLOR);
        JButton btnCancel = createStyledButton("Hủy", new Color(149, 165, 166));

        btnOK.setPreferredSize(new Dimension(120, 35));
        btnCancel.setPreferredSize(new Dimension(120, 35));

        buttonPanel.add(btnOK);
        buttonPanel.add(btnCancel);

        dialog.add(buttonPanel, BorderLayout.SOUTH);

        // Result holder
        final boolean[] success = {false};

        // Button actions
        btnOK.addActionListener(e -> {
            try {
                String id = tfId.getText().trim();
                String seatsText = tfSeats.getText().trim();

                if (id.isEmpty() || seatsText.isEmpty()) {
                    JOptionPane.showMessageDialog(dialog,
                            "Vui lòng điền đầy đủ thông tin!",
                            "Lỗi",
                            JOptionPane.ERROR_MESSAGE);
                    return;
                }

                int seats = Integer.parseInt(seatsText);
                if (seats <= 0) {
                    JOptionPane.showMessageDialog(dialog,
                            "Số chỗ phải lớn hơn 0!",
                            "Lỗi",
                            JOptionPane.ERROR_MESSAGE);
                    return;
                }

                TableStatus status = (TableStatus) cbStatus.getSelectedItem();
                tableManager.add(new TableEntity(id, seats, status));
                success[0] = true;
                dialog.dispose();

            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog,
                        "Số chỗ phải là số nguyên!",
                        "Lỗi",
                        JOptionPane.ERROR_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog,
                        ex.getMessage(),
                        "Lỗi",
                        JOptionPane.ERROR_MESSAGE);
            }
        });

        btnCancel.addActionListener(e -> dialog.dispose());

        // Dialog setup
        dialog.setSize(400, 350);
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);

        if (success[0]) {
            refresh();
            JOptionPane.showMessageDialog(this,
                    "Đã thêm bàn thành công!",
                    "Thành công",
                    JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void handleDeleteTable() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this,
                    "Vui lòng chọn một bàn để xóa!",
                    "Thông báo",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        String id = (String) model.getValueAt(row, 0);
        String seats = model.getValueAt(row, 1).toString();
        String status = model.getValueAt(row, 2).toString();

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Bạn có chắc chắn muốn xóa bàn này?\n" +
                        "ID: " + id + "\n" +
                        "Số chỗ: " + seats + "\n" +
                        "Trạng thái: " + status,
                "Xác nhận xóa",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                tableManager.delete(id);
                refresh();
                JOptionPane.showMessageDialog(this,
                        "Đã xóa bàn thành công!",
                        "Thành công",
                        JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this,
                        ex.getMessage(),
                        "Lỗi",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void handleChangeStatus() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this,
                    "Vui lòng chọn một bàn để đổi trạng thái!",
                    "Thông báo",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        String id = (String) model.getValueAt(row, 0);
        String currentStatus = model.getValueAt(row, 2).toString();

        JDialog dialog = new JDialog(this, "Đổi trạng thái bàn", true);
        dialog.setLayout(new BorderLayout());
        dialog.getContentPane().setBackground(Color.WHITE);

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(PRIMARY_COLOR);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        JLabel title = new JLabel("ĐỔI TRẠNG THÁI BÀN " + id);
        title.setFont(HEADER_FONT);
        title.setForeground(Color.WHITE);
        headerPanel.add(title, BorderLayout.CENTER);

        dialog.add(headerPanel, BorderLayout.NORTH);

        // Content panel
        JPanel contentPanel = new JPanel(new BorderLayout(10, 10));
        contentPanel.setBackground(Color.WHITE);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        JLabel currentLabel = new JLabel("Trạng thái hiện tại: " + getStatusDisplay(currentStatus));
        currentLabel.setFont(REGULAR_FONT);

        JLabel newLabel = new JLabel("Trạng thái mới:");
        newLabel.setFont(REGULAR_FONT);

        JComboBox<TableStatus> cbStatus = new JComboBox<>(TableStatus.values());
        cbStatus.setFont(REGULAR_FONT);
        cbStatus.setBackground(Color.WHITE);
        cbStatus.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));

        JPanel formPanel = new JPanel(new GridLayout(2, 1, 10, 10));
        formPanel.setBackground(Color.WHITE);
        formPanel.add(currentLabel);

        JPanel comboPanel = new JPanel(new BorderLayout(10, 0));
        comboPanel.setBackground(Color.WHITE);
        comboPanel.add(newLabel, BorderLayout.WEST);
        comboPanel.add(cbStatus, BorderLayout.CENTER);
        formPanel.add(comboPanel);

        contentPanel.add(formPanel, BorderLayout.CENTER);
        dialog.add(contentPanel, BorderLayout.CENTER);

        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        buttonPanel.setBackground(Color.WHITE);
        buttonPanel.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(200, 200, 200)));

        JButton btnOK = createStyledButton("Cập nhật", WARNING_COLOR);
        JButton btnCancel = createStyledButton("Hủy", new Color(149, 165, 166));

        btnOK.setPreferredSize(new Dimension(120, 35));
        btnCancel.setPreferredSize(new Dimension(120, 35));

        buttonPanel.add(btnOK);
        buttonPanel.add(btnCancel);

        dialog.add(buttonPanel, BorderLayout.SOUTH);

        // Result holder
        final boolean[] success = {false};

        // Button actions
        btnOK.addActionListener(e -> {
            try {
                TableStatus newStatus = (TableStatus) cbStatus.getSelectedItem();
                tableManager.setStatus(id, newStatus);
                success[0] = true;
                dialog.dispose();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog,
                        ex.getMessage(),
                        "Lỗi",
                        JOptionPane.ERROR_MESSAGE);
            }
        });

        btnCancel.addActionListener(e -> dialog.dispose());

        // Dialog setup
        dialog.setSize(400, 300);
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);

        if (success[0]) {
            refresh();
            JOptionPane.showMessageDialog(this,
                    "Đã cập nhật trạng thái bàn thành công!",
                    "Thành công",
                    JOptionPane.INFORMATION_MESSAGE);
        }
    }

    /* ================= HELPER METHODS ================= */

    private JLabel createFormLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(REGULAR_FONT);
        label.setForeground(new Color(44, 62, 80));
        return label;
    }

    private JTextField createStyledTextField() {
        JTextField field = new JTextField();
        field.setFont(REGULAR_FONT);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));
        return field;
    }

    private String getStatusDisplay(String status) {
        switch (status) {
            case "AVAILABLE": return "Trống";
            case "OCCUPIED": return "Đang dùng";
            case "RESERVED": return "Đã đặt";
            case "CLEANING": return "Đang dọn";
            default: return status;
        }
    }

    /* ================= CUSTOM RENDERER ================= */

    private class StatusCellRenderer extends javax.swing.table.DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                                                       boolean isSelected, boolean hasFocus, int row, int column) {
            JLabel label = (JLabel) super.getTableCellRendererComponent(
                    table, value, isSelected, hasFocus, row, column);

            label.setHorizontalAlignment(SwingConstants.CENTER);

            if (value != null) {
                String status = value.toString();
                label.setText(getStatusDisplay(status));

                // Set color based on status
                switch (status) {
                    case "AVAILABLE":
                        label.setForeground(SUCCESS_COLOR);
                        break;
                    case "OCCUPIED":
                        label.setForeground(WARNING_COLOR);
                        break;
                    case "RESERVED":
                        label.setForeground(new Color(155, 89, 182));
                        break;
                    case "CLEANING":
                        label.setForeground(DANGER_COLOR);
                        break;
                }
            }

            return label;
        }
    }
}