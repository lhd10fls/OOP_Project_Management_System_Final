package app.ui;

import app.model.Staff;
import app.model.user.User;
import app.service.StaffManager;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;

public class StaffFrame extends JFrame {
    private final StaffManager staffManager;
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
    private final Color INFO_COLOR = new Color(155, 89, 182);

    // Fonts
    private final Font TITLE_FONT = new Font("Segoe UI", Font.BOLD, 24);
    private final Font HEADER_FONT = new Font("Segoe UI Semibold", Font.BOLD, 14);
    private final Font REGULAR_FONT = new Font("Segoe UI", Font.PLAIN, 13);
    private final Font BUTTON_FONT = new Font("Segoe UI Semibold", Font.PLAIN, 13);
    private final Font TABLE_FONT = new Font("Segoe UI", Font.PLAIN, 12);

    public StaffFrame(StaffManager staffManager, User user) {
        this.staffManager = staffManager;

        setTitle("Quản lý Nhân viên");
        setSize(900, 550);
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

        // ===== SEARCH PANEL =====
        JPanel searchPanel = createSearchPanel();
        mainPanel.add(searchPanel, BorderLayout.NORTH);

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

        JLabel title = new JLabel("QUẢN LÝ NHÂN VIÊN");
        title.setFont(TITLE_FONT);
        title.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel("Quản lý thông tin nhân viên trong hệ thống");
        subtitle.setFont(REGULAR_FONT);
        subtitle.setForeground(new Color(236, 240, 241));

        titlePanel.add(title, BorderLayout.CENTER);
        titlePanel.add(subtitle, BorderLayout.SOUTH);

        return titlePanel;
    }

    private JPanel createSearchPanel() {
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        searchPanel.setBackground(Color.WHITE);
        searchPanel.setBorder(BorderFactory.createCompoundBorder(
                new TitledBorder(
                        new LineBorder(new Color(200, 200, 200), 1),
                        "Tìm kiếm nhân viên",
                        TitledBorder.LEFT,
                        TitledBorder.TOP,
                        HEADER_FONT,
                        PRIMARY_COLOR
                ),
                BorderFactory.createEmptyBorder(10, 15, 10, 15)
        ));

        JLabel searchLabel = new JLabel("Tìm theo tên:");
        searchLabel.setFont(REGULAR_FONT);

        JTextField tfSearch = new JTextField(20);
        tfSearch.setFont(REGULAR_FONT);
        tfSearch.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));

        JButton btnSearch = createStyledButton("Tìm kiếm", SECONDARY_COLOR);
        JButton btnAll = createStyledButton("Hiển thị tất cả", INFO_COLOR);

        btnSearch.setPreferredSize(new Dimension(120, 35));
        btnAll.setPreferredSize(new Dimension(150, 35));

        searchPanel.add(searchLabel);
        searchPanel.add(tfSearch);
        searchPanel.add(btnSearch);
        searchPanel.add(btnAll);

        // Event listeners
        btnAll.addActionListener(e -> refresh());
        btnSearch.addActionListener(e -> {
            String keyword = tfSearch.getText().trim();
            if (keyword.isEmpty()) {
                refresh();
                return;
            }

            model.setRowCount(0);
            for (Staff s : staffManager.searchByName(keyword)) {
                model.addRow(new Object[]{s.getId(), s.getFullName(), s.getPhone(), s.getPosition()});
            }

            if (model.getRowCount() == 0) {
                JOptionPane.showMessageDialog(this,
                        "Không tìm thấy nhân viên với từ khóa: " + keyword,
                        "Kết quả tìm kiếm",
                        JOptionPane.INFORMATION_MESSAGE);
            }
        });

        return searchPanel;
    }

    private JPanel createTablePanel() {
        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBackground(Color.WHITE);
        tablePanel.setBorder(BorderFactory.createCompoundBorder(
                new TitledBorder(
                        new LineBorder(new Color(200, 200, 200), 1),
                        "Danh sách nhân viên",
                        TitledBorder.LEFT,
                        TitledBorder.TOP,
                        HEADER_FONT,
                        PRIMARY_COLOR
                ),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));

        // Create table model
        model = new DefaultTableModel(
                new String[]{"ID", "Họ tên", "Số điện thoại", "Chức vụ"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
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
        table.getColumnModel().getColumn(1).setPreferredWidth(200);
        table.getColumnModel().getColumn(2).setPreferredWidth(150);
        table.getColumnModel().getColumn(3).setPreferredWidth(150);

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

        // Total staff card
        JPanel totalPanel = createStatCard("Tổng nhân viên", "0", PRIMARY_COLOR);
        totalPanel.setName("totalCard");

        // Service staff card
        JPanel servicePanel = createStatCard("Nhân viên phục vụ", "0", SUCCESS_COLOR);
        servicePanel.setName("serviceCard");

        // Manager card
        JPanel managerPanel = createStatCard("Quản lý", "0", WARNING_COLOR);
        managerPanel.setName("managerCard");

        statsPanel.add(totalPanel);
        statsPanel.add(servicePanel);
        statsPanel.add(managerPanel);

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
        JLabel infoLabel = new JLabel("Chọn một nhân viên để thực hiện thao tác");
        infoLabel.setFont(REGULAR_FONT);
        infoLabel.setForeground(new Color(100, 100, 100));

        // Right: Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonPanel.setBackground(BACKGROUND_COLOR);

        JButton btnAdd = createStyledButton("Thêm nhân viên", SUCCESS_COLOR);
        JButton btnEdit = createStyledButton("Sửa thông tin", WARNING_COLOR);
        JButton btnDel = createStyledButton("Xóa nhân viên", DANGER_COLOR);

        Dimension btnSize = new Dimension(160, 40);
        btnAdd.setPreferredSize(btnSize);
        btnEdit.setPreferredSize(btnSize);
        btnDel.setPreferredSize(btnSize);

        buttonPanel.add(btnAdd);
        buttonPanel.add(btnEdit);
        buttonPanel.add(btnDel);

        actionPanel.add(infoLabel, BorderLayout.WEST);
        actionPanel.add(buttonPanel, BorderLayout.EAST);

        // Add event listeners
        btnAdd.addActionListener(e -> handleAddStaff());
        btnEdit.addActionListener(e -> handleEditStaff());
        btnDel.addActionListener(e -> handleDeleteStaff());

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
        for (Staff s : staffManager.getAll()) {
            model.addRow(new Object[]{s.getId(), s.getFullName(), s.getPhone(), s.getPosition()});
        }
        updateStatistics();
    }

    private void updateStatistics() {
        var allStaff = staffManager.getAll();

        // Calculate statistics
        int totalStaff = allStaff.size();
        int serviceStaff = (int) allStaff.stream()
                .filter(s -> "Phục vụ".equalsIgnoreCase(s.getPosition()))
                .count();
        int managerStaff = (int) allStaff.stream()
                .filter(s -> "Quản lý".equalsIgnoreCase(s.getPosition()))
                .count();

        // Update stat cards
        JPanel statsPanel = (JPanel) ((JPanel) getContentPane().getComponent(1)).getComponent(2);

        for (Component card : statsPanel.getComponents()) {
            if (card instanceof JPanel) {
                String name = card.getName();
                JLabel valueLabel = (JLabel) ((BorderLayout) ((JPanel) card).getLayout()).getLayoutComponent(BorderLayout.CENTER);

                if ("totalCard".equals(name)) {
                    valueLabel.setText(String.valueOf(totalStaff));
                } else if ("serviceCard".equals(name)) {
                    valueLabel.setText(String.valueOf(serviceStaff));
                } else if ("managerCard".equals(name)) {
                    valueLabel.setText(String.valueOf(managerStaff));
                }
            }
        }
    }

    /* ================= ACTION HANDLERS ================= */

    private void handleAddStaff() {
        Staff newStaff = inputStaff(null);
        if (newStaff == null) return;

        try {
            staffManager.add(newStaff);
            refresh();
            JOptionPane.showMessageDialog(this,
                    "Đã thêm nhân viên thành công!\n" +
                            "ID: " + newStaff.getId() + "\n" +
                            "Họ tên: " + newStaff.getFullName(),
                    "Thành công",
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    ex.getMessage(),
                    "Lỗi",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleEditStaff() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this,
                    "Vui lòng chọn một nhân viên để sửa!",
                    "Thông báo",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        String id = (String) model.getValueAt(row, 0);
        Staff old = staffManager.findById(id);

        if (old == null) {
            JOptionPane.showMessageDialog(this,
                    "Không tìm thấy nhân viên với ID: " + id,
                    "Lỗi",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        Staff updated = inputStaff(old);
        if (updated == null) return;

        try {
            staffManager.update(updated);
            refresh();
            JOptionPane.showMessageDialog(this,
                    "Đã cập nhật thông tin nhân viên thành công!",
                    "Thành công",
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    ex.getMessage(),
                    "Lỗi",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleDeleteStaff() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this,
                    "Vui lòng chọn một nhân viên để xóa!",
                    "Thông báo",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        String id = (String) model.getValueAt(row, 0);
        String name = (String) model.getValueAt(row, 1);
        String position = (String) model.getValueAt(row, 3);

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Bạn có chắc chắn muốn xóa nhân viên này?\n\n" +
                        "ID: " + id + "\n" +
                        "Họ tên: " + name + "\n" +
                        "Chức vụ: " + position + "\n\n" +
                        "Thao tác này không thể hoàn tác!",
                "Xác nhận xóa nhân viên",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                staffManager.delete(id);
                refresh();
                JOptionPane.showMessageDialog(this,
                        "Đã xóa nhân viên thành công!",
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

    private Staff inputStaff(Staff old) {
        JDialog dialog = new JDialog(this, old == null ? "Thêm nhân viên mới" : "Sửa thông tin nhân viên", true);
        dialog.setLayout(new BorderLayout());
        dialog.getContentPane().setBackground(Color.WHITE);

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(PRIMARY_COLOR);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        JLabel title = new JLabel(old == null ? "THÊM NHÂN VIÊN MỚI" : "SỬA THÔNG TIN NHÂN VIÊN");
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

        JTextField tfId = createStyledTextField(old == null ? "" : old.getId());
        JTextField tfName = createStyledTextField(old == null ? "" : old.getFullName());
        JTextField tfPhone = createStyledTextField(old == null ? "" : old.getPhone());
        JTextField tfPosition = createStyledTextField(old == null ? "" : old.getPosition());

        if (old != null) {
            tfId.setEnabled(false);
            tfId.setBackground(new Color(240, 240, 240));
        }

        // Add components
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.3;
        formPanel.add(createFormLabel("ID nhân viên:"), gbc);

        gbc.gridx = 1; gbc.weightx = 0.7;
        formPanel.add(tfId, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(createFormLabel("Họ và tên:"), gbc);

        gbc.gridx = 1;
        formPanel.add(tfName, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        formPanel.add(createFormLabel("Số điện thoại:"), gbc);

        gbc.gridx = 1;
        formPanel.add(tfPhone, gbc);

        gbc.gridx = 0; gbc.gridy = 3;
        formPanel.add(createFormLabel("Chức vụ:"), gbc);

        gbc.gridx = 1;
        formPanel.add(tfPosition, gbc);

        // Suggestions for position
        JLabel suggestionLabel = new JLabel("(Ví dụ: Phục vụ, Quản lý, Đầu bếp, Thu ngân)");
        suggestionLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        suggestionLabel.setForeground(new Color(100, 100, 100));

        gbc.gridx = 1; gbc.gridy = 4; gbc.insets = new Insets(0, 5, 0, 5);
        formPanel.add(suggestionLabel, gbc);

        dialog.add(formPanel, BorderLayout.CENTER);

        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        buttonPanel.setBackground(Color.WHITE);
        buttonPanel.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(200, 200, 200)));

        JButton btnOK = createStyledButton("Lưu", SUCCESS_COLOR);
        JButton btnCancel = createStyledButton("Hủy", new Color(149, 165, 166));

        btnOK.setPreferredSize(new Dimension(120, 35));
        btnCancel.setPreferredSize(new Dimension(120, 35));

        buttonPanel.add(btnOK);
        buttonPanel.add(btnCancel);

        dialog.add(buttonPanel, BorderLayout.SOUTH);

        // Result holder
        final Staff[] result = {null};

        // Button actions
        btnOK.addActionListener(e -> {
            try {
                String id = tfId.getText().trim();
                String name = tfName.getText().trim();
                String phone = tfPhone.getText().trim();
                String position = tfPosition.getText().trim();

                if (id.isEmpty() || name.isEmpty()) {
                    JOptionPane.showMessageDialog(dialog,
                            "Vui lòng điền đầy đủ ID và Họ tên!",
                            "Lỗi nhập liệu",
                            JOptionPane.ERROR_MESSAGE);
                    return;
                }

                result[0] = new Staff(id, name, phone, position);
                dialog.dispose();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog,
                        "Lỗi: " + ex.getMessage(),
                        "Lỗi nhập liệu",
                        JOptionPane.ERROR_MESSAGE);
            }
        });

        btnCancel.addActionListener(e -> {
            result[0] = null;
            dialog.dispose();
        });

        // Dialog setup
        dialog.setSize(450, 400);
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);

        return result[0];
    }

    /* ================= HELPER METHODS ================= */

    private JLabel createFormLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(REGULAR_FONT);
        label.setForeground(new Color(44, 62, 80));
        return label;
    }

    private JTextField createStyledTextField() {
        return createStyledTextField("");
    }

    private JTextField createStyledTextField(String text) {
        JTextField field = new JTextField(text);
        field.setFont(REGULAR_FONT);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));
        return field;
    }
}