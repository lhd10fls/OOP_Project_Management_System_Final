package app.ui;

import app.model.Dish;
import app.model.enums.DishStatus;
import app.model.enums.Role;
import app.model.user.User;
import app.service.DishManager;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.util.List;

public class DishFrame extends JFrame {

    private final DishManager dishManager;
    private final DefaultTableModel model;
    private final JTable table;

    // Colors
    private final Color PRIMARY_COLOR = new Color(41, 128, 185);
    private final Color SECONDARY_COLOR = new Color(52, 152, 219);
    private final Color BACKGROUND_COLOR = new Color(245, 245, 245);
    private final Color TABLE_HEADER_COLOR = new Color(52, 73, 94);
    private final Color TABLE_ROW_COLOR = new Color(255, 255, 255);
    private final Color TABLE_ALT_ROW_COLOR = new Color(248, 249, 250);
    private final Color BUTTON_COLOR = new Color(46, 204, 113);
    private final Color DELETE_BUTTON_COLOR = new Color(231, 76, 60);

    // Fonts
    private final Font TITLE_FONT = new Font("Segoe UI", Font.BOLD, 24);
    private final Font HEADER_FONT = new Font("Segoe UI Semibold", Font.BOLD, 14);
    private final Font REGULAR_FONT = new Font("Segoe UI", Font.PLAIN, 13);
    private final Font BUTTON_FONT = new Font("Segoe UI Semibold", Font.PLAIN, 13);
    private final Font TABLE_FONT = new Font("Segoe UI", Font.PLAIN, 12);

    public DishFrame(DishManager dishManager, User user) {
        this.dishManager = dishManager;

        setTitle("Quản lý Món ăn");
        setSize(1000, 650);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(BACKGROUND_COLOR);

        // ===== Title Panel =====
        JPanel titlePanel = createTitlePanel();
        add(titlePanel, BorderLayout.NORTH);

        // ===== Main Content Panel =====
        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBackground(BACKGROUND_COLOR);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // ===== Left Panel: Search =====
        JPanel searchPanel = createSearchPanel();
        mainPanel.add(searchPanel, BorderLayout.WEST);

        // ===== Center: Table =====
        model = new DefaultTableModel(
                new String[]{"ID", "Tên món", "Loại", "Giá (VNĐ)", "Trạng thái"}, 0
        ) {
            public boolean isCellEditable(int r, int c) { return false; }
            public Class<?> getColumnClass(int column) {
                return column == 3 ? Double.class : String.class;
            }
        };

        table = new JTable(model) {
            @Override
            public Component prepareRenderer(javax.swing.table.TableCellRenderer renderer, int row, int column) {
                Component c = super.prepareRenderer(renderer, row, column);
                if (!isRowSelected(row)) {
                    c.setBackground(row % 2 == 0 ? TABLE_ROW_COLOR : TABLE_ALT_ROW_COLOR);
                }
                return c;
            }
        };

        table.setFont(TABLE_FONT);
        table.setRowHeight(35);
        table.setSelectionBackground(new Color(52, 152, 219, 100));
        table.setSelectionForeground(Color.BLACK);
        table.setGridColor(new Color(221, 221, 221));
        table.setShowGrid(true);
        table.setIntercellSpacing(new Dimension(1, 1));

        // Customize table header
        JTableHeader header = table.getTableHeader();
        header.setBackground(TABLE_HEADER_COLOR);
        header.setForeground(Color.WHITE);
        header.setFont(HEADER_FONT);
        header.setReorderingAllowed(false);

        // Customize column widths
        table.getColumnModel().getColumn(0).setPreferredWidth(80);
        table.getColumnModel().getColumn(1).setPreferredWidth(200);
        table.getColumnModel().getColumn(2).setPreferredWidth(150);
        table.getColumnModel().getColumn(3).setPreferredWidth(100);
        table.getColumnModel().getColumn(4).setPreferredWidth(120);

        // Format price column
        table.getColumnModel().getColumn(3).setCellRenderer(new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel label = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                label.setHorizontalAlignment(SwingConstants.RIGHT);
                if (value instanceof Double) {
                    label.setText(String.format("%,.0f", (Double) value));
                }
                return label;
            }
        });

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
                BorderFactory.createEmptyBorder(2, 2, 2, 2)
        ));
        scroll.getViewport().setBackground(Color.WHITE);
        mainPanel.add(scroll, BorderLayout.CENTER);

        add(mainPanel, BorderLayout.CENTER);

        // ===== Bottom: Action Buttons =====
        JPanel buttonPanel = createButtonPanel(user);
        add(buttonPanel, BorderLayout.SOUTH);

        // ===== Load initial data =====
        refresh(dishManager.getAll());

        // ===== Event Listeners =====
        setupEventListeners(user);
    }

    private JPanel createTitlePanel() {
        JPanel titlePanel = new JPanel(new BorderLayout());
        titlePanel.setBackground(PRIMARY_COLOR);
        titlePanel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        JLabel title = new JLabel("DANH SÁCH MÓN ĂN");
        title.setFont(TITLE_FONT);
        title.setForeground(Color.WHITE);
        title.setHorizontalAlignment(SwingConstants.CENTER);

        JLabel subtitle = new JLabel("Quản lý thông tin các món ăn trong hệ thống");
        subtitle.setFont(REGULAR_FONT);
        subtitle.setForeground(new Color(236, 240, 241));
        subtitle.setHorizontalAlignment(SwingConstants.CENTER);

        titlePanel.add(title, BorderLayout.CENTER);
        titlePanel.add(subtitle, BorderLayout.SOUTH);

        return titlePanel;
    }

    private JPanel createSearchPanel() {
        JPanel searchPanel = new JPanel();
        searchPanel.setLayout(new BoxLayout(searchPanel, BoxLayout.Y_AXIS));
        searchPanel.setBackground(Color.WHITE);
        searchPanel.setBorder(BorderFactory.createCompoundBorder(
                new TitledBorder(
                        new LineBorder(new Color(200, 200, 200), 1),
                        "Tìm kiếm & Lọc",
                        TitledBorder.LEFT,
                        TitledBorder.TOP,
                        HEADER_FONT,
                        PRIMARY_COLOR
                ),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));
        searchPanel.setPreferredSize(new Dimension(280, 0)); // Giảm chiều rộng

        // Search field - Ô Từ khóa nhỏ hơn
        JPanel searchFieldPanel = new JPanel(new BorderLayout(5, 0));
        searchFieldPanel.setBackground(Color.WHITE);

        JTextField tfSearch = new JTextField();
        tfSearch.setFont(REGULAR_FONT);
        tfSearch.setPreferredSize(new Dimension(80, 5));
        tfSearch.setMaximumSize(new Dimension(80, 5));
        tfSearch.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                BorderFactory.createEmptyBorder(6, 8, 6, 8) // Giảm padding
        ));

        JLabel lblKeyword = new JLabel("Từ khóa:");
        lblKeyword.setFont(REGULAR_FONT);
        lblKeyword.setForeground(new Color(44, 62, 80));

        searchFieldPanel.add(lblKeyword, BorderLayout.NORTH);
        searchFieldPanel.add(tfSearch, BorderLayout.CENTER);

        // Search button - nhỏ hơn
        JButton btnSearch = createStyledButton("Tìm kiếm", BUTTON_COLOR);
        btnSearch.setPreferredSize(new Dimension(120, 32)); // Nhỏ hơn
        btnSearch.setMaximumSize(new Dimension(120, 32));
        btnSearch.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        // Buttons panel - SẮP XẾP THEO CHIỀU DỌC
        JPanel buttonsPanel = new JPanel();
        buttonsPanel.setLayout(new BoxLayout(buttonsPanel, BoxLayout.Y_AXIS));
        buttonsPanel.setBackground(Color.WHITE);
        buttonsPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton btnAll = createStyledButton("Hiển thị tất cả", SECONDARY_COLOR);
        JButton btnSortName = createStyledButton("Sắp xếp theo tên", SECONDARY_COLOR);
        JButton btnSortPrice = createStyledButton("Sắp xếp theo giá", SECONDARY_COLOR);

        // Đặt kích thước cố định và hiển thị đầy đủ nội dung
        Dimension buttonSize = new Dimension(200, 35); // ĐỦ RỘNG ĐỂ HIỂN THỊ
        btnAll.setPreferredSize(buttonSize);
        btnAll.setMaximumSize(buttonSize);
        btnAll.setMinimumSize(buttonSize);

        btnSortName.setPreferredSize(buttonSize);
        btnSortName.setMaximumSize(buttonSize);
        btnSortName.setMinimumSize(buttonSize);

        btnSortPrice.setPreferredSize(buttonSize);
        btnSortPrice.setMaximumSize(buttonSize);
        btnSortPrice.setMinimumSize(buttonSize);

        // Căn chỉnh sang trái
        btnAll.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnSortName.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnSortPrice.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Thêm khoảng cách giữa các button
        buttonsPanel.add(btnAll);
        buttonsPanel.add(Box.createVerticalStrut(8)); // Khoảng cách
        buttonsPanel.add(btnSortName);
        buttonsPanel.add(Box.createVerticalStrut(8));
        buttonsPanel.add(btnSortPrice);

        // Add components to search panel
        searchPanel.add(searchFieldPanel);
        searchPanel.add(Box.createVerticalStrut(10));
        searchPanel.add(btnSearch);
        searchPanel.add(Box.createVerticalStrut(20));
        searchPanel.add(buttonsPanel);

        // Store references
        searchPanel.putClientProperty("tfSearch", tfSearch);
        searchPanel.putClientProperty("btnSearch", btnSearch);
        searchPanel.putClientProperty("btnAll", btnAll);
        searchPanel.putClientProperty("btnSortName", btnSortName);
        searchPanel.putClientProperty("btnSortPrice", btnSortPrice);

        return searchPanel;
    }

    private JPanel createButtonPanel(User user) {
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 15));
        buttonPanel.setBackground(BACKGROUND_COLOR);
        buttonPanel.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(200, 200, 200)));

        JButton btnAdd = createStyledButton("Thêm mới", BUTTON_COLOR);
        JButton btnEdit = createStyledButton("Chỉnh sửa", SECONDARY_COLOR);
        JButton btnDel = createStyledButton("Xóa", DELETE_BUTTON_COLOR);

        // Set button sizes
        Dimension btnSize = new Dimension(150, 45);
        btnAdd.setPreferredSize(btnSize);
        btnEdit.setPreferredSize(btnSize);
        btnDel.setPreferredSize(btnSize);

        // Disable delete for STAFF
        if (user.getRole() == Role.STAFF) {
            btnDel.setEnabled(false);
            btnDel.setBackground(new Color(200, 200, 200));
        }

        buttonPanel.add(btnAdd);
        buttonPanel.add(btnEdit);
        buttonPanel.add(btnDel);

        // Store references
        buttonPanel.putClientProperty("btnAdd", btnAdd);
        buttonPanel.putClientProperty("btnEdit", btnEdit);
        buttonPanel.putClientProperty("btnDel", btnDel);
        return buttonPanel;
    }

    private JButton createStyledButton(String text, Color bgColor) {
        JButton button = new JButton(text);
        button.setFont(BUTTON_FONT);
        button.setBackground(bgColor);
        button.setForeground(Color.WHITE);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(bgColor.darker(), 1),
                BorderFactory.createEmptyBorder(8, 15, 8, 15) // Giảm padding cho button nhỏ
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

    private void setupEventListeners(User user) {
        // Get components from panels
        JPanel searchPanel = (JPanel) ((JPanel) getContentPane().getComponent(1)).getComponent(0);
        JPanel buttonPanel = (JPanel) getContentPane().getComponent(2);

        JTextField tfSearch = (JTextField) searchPanel.getClientProperty("tfSearch");
        JButton btnSearch = (JButton) searchPanel.getClientProperty("btnSearch");
        JButton btnAll = (JButton) searchPanel.getClientProperty("btnAll");
        JButton btnSortName = (JButton) searchPanel.getClientProperty("btnSortName");
        JButton btnSortPrice = (JButton) searchPanel.getClientProperty("btnSortPrice");

        JButton btnAdd = (JButton) buttonPanel.getClientProperty("btnAdd");
        JButton btnEdit = (JButton) buttonPanel.getClientProperty("btnEdit");
        JButton btnDel = (JButton) buttonPanel.getClientProperty("btnDel");

        // Event listeners
        btnAll.addActionListener(e -> refresh(dishManager.getAll()));

        btnSearch.addActionListener(e -> {
            String keyword = tfSearch.getText().trim();
            if (!keyword.isEmpty()) {
                refresh(dishManager.searchByName(keyword));
            }
        });

        btnSortName.addActionListener(e -> refresh(dishManager.sortByNameAsc()));
        btnSortPrice.addActionListener(e -> refresh(dishManager.sortByPriceAsc()));

        btnAdd.addActionListener(e -> {
            Dish d = inputDish(null);
            if (d == null) return;
            try {
                dishManager.add(d);
                refresh(dishManager.getAll());
                JOptionPane.showMessageDialog(this,
                        "Thêm món ăn thành công!",
                        "Thành công",
                        JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnEdit.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this,
                        "Vui lòng chọn 1 dòng để chỉnh sửa!",
                        "Thông báo",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }
            String id = (String) model.getValueAt(row, 0);
            Dish old = dishManager.findById(id);
            Dish updated = inputDish(old);
            if (updated == null) return;
            try {
                dishManager.update(updated);
                refresh(dishManager.getAll());
                JOptionPane.showMessageDialog(this,
                        "Cập nhật thành công!",
                        "Thành công",
                        JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnDel.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this,
                        "Vui lòng chọn 1 dòng để xóa!",
                        "Thông báo",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }
            String id = (String) model.getValueAt(row, 0);
            String name = (String) model.getValueAt(row, 1);

            int ok = JOptionPane.showConfirmDialog(
                    this,
                    "<html><b>Bạn có chắc chắn muốn xóa món ăn này?</b><br><br>" +
                            "ID: " + id + "<br>" +
                            "Tên: " + name + "</html>",
                    "Xác nhận xóa",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE
            );
            if (ok == JOptionPane.YES_OPTION) {
                dishManager.delete(id);
                refresh(dishManager.getAll());
                JOptionPane.showMessageDialog(this,
                        "Đã xóa món ăn thành công!",
                        "Thành công",
                        JOptionPane.INFORMATION_MESSAGE);
            }
        });
    }

    private void refresh(List<Dish> list) {
        model.setRowCount(0);
        for (Dish d : list) {
            model.addRow(new Object[]{
                    d.getId(),
                    d.getName(),
                    d.getCategory(),
                    d.getPrice(),
                    d.getStatus()
            });
        }

        // Update status column colors
        table.getColumnModel().getColumn(4).setCellRenderer(new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel label = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                label.setHorizontalAlignment(SwingConstants.CENTER);

                if (value != null) {
                    String status = value.toString();
                    switch (status) {
                        case "AVAILABLE":
                            label.setForeground(new Color(46, 204, 113));
                            label.setText("🟢 Có sẵn");
                            break;
                        case "OUT_OF_STOCK":
                            label.setForeground(new Color(231, 76, 60));
                            label.setText("🔴 Hết hàng");
                            break;
                        case "COMING_SOON":
                            label.setForeground(new Color(241, 196, 15));
                            label.setText("🟡 Sắp có");
                            break;
                        default:
                            label.setText(status.toString());
                    }
                }

                return label;
            }
        });
    }

    private Dish inputDish(Dish old) {
        JDialog dialog = new JDialog(this, old == null ? "Thêm món ăn mới" : "Cập nhật món ăn", true);
        dialog.setLayout(new BorderLayout());
        dialog.getContentPane().setBackground(Color.WHITE);

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(PRIMARY_COLOR);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        JLabel title = new JLabel(old == null ? "THÊM MÓN ĂN MỚI" : "CẬP NHẬT MÓN ĂN");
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
        gbc.insets = new Insets(5, 5, 10, 5);

        JTextField tfId = createStyledTextField(old == null ? "" : old.getId());
        JTextField tfName = createStyledTextField(old == null ? "" : old.getName());
        JTextField tfCat = createStyledTextField(old == null ? "" : old.getCategory());
        JTextField tfPrice = createStyledTextField(old == null ? "" : String.valueOf(old == null ? "" : old.getPrice()));
        JComboBox<DishStatus> cbStatus = new JComboBox<>(DishStatus.values());

        // Style combo box
        cbStatus.setFont(REGULAR_FONT);
        cbStatus.setBackground(Color.WHITE);
        cbStatus.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));

        if (old != null) {
            cbStatus.setSelectedItem(old.getStatus());
            tfId.setEnabled(false);
            tfId.setBackground(new Color(240, 240, 240));
        }

        // Add components
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.3;
        formPanel.add(createFormLabel("ID món ăn:"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.7;
        formPanel.add(tfId, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(createFormLabel("Tên món ăn:"), gbc);
        gbc.gridx = 1;
        formPanel.add(tfName, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        formPanel.add(createFormLabel("Loại món:"), gbc);
        gbc.gridx = 1;
        formPanel.add(tfCat, gbc);

        gbc.gridx = 0; gbc.gridy = 3;
        formPanel.add(createFormLabel("Giá (VNĐ):"), gbc);
        gbc.gridx = 1;
        formPanel.add(tfPrice, gbc);

        gbc.gridx = 0; gbc.gridy = 4;
        formPanel.add(createFormLabel("Trạng thái:"), gbc);
        gbc.gridx = 1;
        formPanel.add(cbStatus, gbc);

        dialog.add(formPanel, BorderLayout.CENTER);

        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        buttonPanel.setBackground(Color.WHITE);
        buttonPanel.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(200, 200, 200)));

        JButton btnOK = createStyledButton("💾 Lưu", BUTTON_COLOR);
        JButton btnCancel = createStyledButton("Hủy", new Color(149, 165, 166));

        btnOK.setPreferredSize(new Dimension(120, 40));
        btnCancel.setPreferredSize(new Dimension(120, 40));

        buttonPanel.add(btnOK);
        buttonPanel.add(btnCancel);

        dialog.add(buttonPanel, BorderLayout.SOUTH);

        // Result holder
        final Dish[] result = {null};

        // Button actions
        btnOK.addActionListener(e -> {
            try {
                String id = tfId.getText().trim();
                String name = tfName.getText().trim();
                String cat = tfCat.getText().trim();
                String priceText = tfPrice.getText().trim();

                if (id.isEmpty() || name.isEmpty() || cat.isEmpty() || priceText.isEmpty()) {
                    throw new IllegalArgumentException("Vui lòng điền đầy đủ thông tin!");
                }

                double price = Double.parseDouble(priceText);
                if (price < 0) {
                    throw new IllegalArgumentException("Giá không được âm!");
                }

                DishStatus st = (DishStatus) cbStatus.getSelectedItem();
                result[0] = new Dish(id, name, cat, price, st);
                dialog.dispose();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog,
                        "Giá phải là số hợp lệ!",
                        "Lỗi nhập liệu",
                        JOptionPane.ERROR_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog,
                        ex.getMessage(),
                        "Lỗi nhập liệu",
                        JOptionPane.ERROR_MESSAGE);
            }
        });

        btnCancel.addActionListener(e -> {
            result[0] = null;
            dialog.dispose();
        });

        // Dialog setup
        dialog.setSize(500, 450);
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);

        return result[0];
    }

    private JLabel createFormLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(REGULAR_FONT);
        label.setForeground(new Color(44, 62, 80));
        return label;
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