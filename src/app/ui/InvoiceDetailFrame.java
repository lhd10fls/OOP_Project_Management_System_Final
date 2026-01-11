package app.ui;

import app.model.Invoice;
import app.model.InvoiceItem;
import app.service.InvoiceManager;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.text.NumberFormat;
import java.util.Locale;

public class InvoiceDetailFrame extends JFrame {

    private final Invoice invoice;
    private final InvoiceManager invoiceManager;

    private JTable tblItems;
    private DefaultTableModel tblModel;

    private JTextField txtDishId;
    private JTextField txtDishName;
    private JTextField txtUnitPrice;
    private JSpinner spQty;

    // Colors
    private final Color PRIMARY_COLOR = new Color(155, 89, 182);
    private final Color SECONDARY_COLOR = new Color(142, 68, 173);
    private final Color BACKGROUND_COLOR = new Color(245, 245, 245);
    private final Color TABLE_HEADER_COLOR = new Color(52, 73, 94);
    private final Color BUTTON_COLOR = new Color(46, 204, 113);
    private final Color UPDATE_BUTTON_COLOR = new Color(241, 196, 15);
    private final Color TOTAL_PANEL_COLOR = new Color(41, 128, 185);

    // Fonts
    private final Font TITLE_FONT = new Font("Segoe UI", Font.BOLD, 22);
    private final Font HEADER_FONT = new Font("Segoe UI Semibold", Font.BOLD, 14);
    private final Font REGULAR_FONT = new Font("Segoe UI", Font.PLAIN, 13);
    private final Font BUTTON_FONT = new Font("Segoe UI Semibold", Font.PLAIN, 13);
    private final Font TABLE_FONT = new Font("Segoe UI", Font.PLAIN, 12);
    private final Font TOTAL_FONT = new Font("Segoe UI", Font.BOLD, 16);

    // Format for currency
    private final NumberFormat currencyFormat = NumberFormat.getCurrencyInstance(new Locale("vi", "VN"));

    public InvoiceDetailFrame(Invoice invoice, InvoiceManager invoiceManager) {
        this.invoice = invoice;
        this.invoiceManager = invoiceManager;

        setTitle("Chi tiết hóa đơn: " + invoice.getId());
        setSize(900, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        getContentPane().setBackground(BACKGROUND_COLOR);

        initUI();
        loadItems();
        updateTotal();
    }

    /* ================= UI ================= */

    private void initUI() {
        setLayout(new BorderLayout(10, 10));

        // ===== HEADER PANEL =====
        JPanel headerPanel = createHeaderPanel();
        add(headerPanel, BorderLayout.NORTH);

        // ===== CENTER PANEL (Table + Form) =====
        JPanel centerPanel = new JPanel(new BorderLayout(15, 15));
        centerPanel.setBackground(BACKGROUND_COLOR);
        centerPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // ===== FORM PANEL =====
        JPanel formPanel = createFormPanel();
        centerPanel.add(formPanel, BorderLayout.NORTH);

        // ===== TABLE PANEL =====
        JPanel tablePanel = createTablePanel();
        centerPanel.add(tablePanel, BorderLayout.CENTER);

        add(centerPanel, BorderLayout.CENTER);

        // ===== FOOTER PANEL (Buttons + Total) =====
        JPanel footerPanel = createFooterPanel();
        add(footerPanel, BorderLayout.SOUTH);
    }

    private JPanel createHeaderPanel() {
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(PRIMARY_COLOR);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        JLabel title = new JLabel("🧾 CHI TIẾT HÓA ĐƠN");
        title.setFont(TITLE_FONT);
        title.setForeground(Color.WHITE);

        JLabel invoiceInfo = new JLabel("Mã HĐ: " + invoice.getId() + " | Ngày: " +
                invoice.getCreatedAt() + " | Nhân viên thực hiện: " + invoice.getStaffName());
        invoiceInfo.setFont(REGULAR_FONT);
        invoiceInfo.setForeground(new Color(236, 240, 241));

        headerPanel.add(title, BorderLayout.NORTH);
        headerPanel.add(invoiceInfo, BorderLayout.CENTER);

        return headerPanel;
    }

    private JPanel createFormPanel() {
        JPanel formPanel = new JPanel();
        formPanel.setLayout(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(BorderFactory.createCompoundBorder(
                new TitledBorder(
                        new LineBorder(new Color(200, 200, 200), 1),
                        "➕ Thêm/Sửa món ăn",
                        TitledBorder.LEFT,
                        TitledBorder.TOP,
                        HEADER_FONT,
                        PRIMARY_COLOR
                ),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 10, 5);

        // Create styled components
        txtDishId = createStyledTextField(10);
        txtDishName = createStyledTextField(20);
        txtUnitPrice = createStyledTextField(10);
        spQty = createStyledSpinner();

        // Labels
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.2;
        formPanel.add(createFormLabel("Mã món ăn:"), gbc);

        gbc.gridx = 1; gbc.weightx = 0.8;
        formPanel.add(txtDishId, gbc);

        gbc.gridx = 2; gbc.weightx = 0.2;
        formPanel.add(createFormLabel("Tên món:"), gbc);

        gbc.gridx = 3; gbc.weightx = 0.8;
        formPanel.add(txtDishName, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(createFormLabel("Số lượng:"), gbc);

        gbc.gridx = 1;
        formPanel.add(spQty, gbc);

        gbc.gridx = 2;
        formPanel.add(createFormLabel("Đơn giá:"), gbc);

        gbc.gridx = 3;
        formPanel.add(txtUnitPrice, gbc);

        return formPanel;
    }

    private JPanel createTablePanel() {
        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBackground(Color.WHITE);
        tablePanel.setBorder(BorderFactory.createCompoundBorder(
                new TitledBorder(
                        new LineBorder(new Color(200, 200, 200), 1),
                        "📋 Danh sách món đã gọi",
                        TitledBorder.LEFT,
                        TitledBorder.TOP,
                        HEADER_FONT,
                        PRIMARY_COLOR
                ),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));

        // Create table model
        tblModel = new DefaultTableModel(
                new String[]{"Mã món", "Tên món", "Số lượng", "Đơn giá", "Thành tiền"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
            @Override
            public Class<?> getColumnClass(int columnIndex) {
                return columnIndex == 2 ? Integer.class :
                        columnIndex >= 3 ? Double.class : String.class;
            }
        };

        // Create table
        tblItems = new JTable(tblModel) {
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
        tblItems.setFont(TABLE_FONT);
        tblItems.setRowHeight(35);
        tblItems.setSelectionBackground(new Color(155, 89, 182, 100));
        tblItems.setSelectionForeground(Color.BLACK);
        tblItems.setGridColor(new Color(221, 221, 221));
        tblItems.setShowGrid(true);

        // Style table header
        JTableHeader header = tblItems.getTableHeader();
        header.setBackground(TABLE_HEADER_COLOR);
        header.setForeground(Color.WHITE);
        header.setFont(HEADER_FONT);
        header.setReorderingAllowed(false);

        // Set column widths
        tblItems.getColumnModel().getColumn(0).setPreferredWidth(100);
        tblItems.getColumnModel().getColumn(1).setPreferredWidth(250);
        tblItems.getColumnModel().getColumn(2).setPreferredWidth(80);
        tblItems.getColumnModel().getColumn(3).setPreferredWidth(120);
        tblItems.getColumnModel().getColumn(4).setPreferredWidth(150);

        // Format currency columns
        tblItems.getColumnModel().getColumn(3).setCellRenderer(new CurrencyCellRenderer());
        tblItems.getColumnModel().getColumn(4).setCellRenderer(new CurrencyCellRenderer());

        // Add selection listener
        tblItems.getSelectionModel().addListSelectionListener(e -> fillFromSelected());

        JScrollPane scrollPane = new JScrollPane(tblItems);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200), 1));
        scrollPane.getViewport().setBackground(Color.WHITE);

        tablePanel.add(scrollPane, BorderLayout.CENTER);

        return tablePanel;
    }

    private JPanel createFooterPanel() {
        JPanel footerPanel = new JPanel(new BorderLayout(10, 10));
        footerPanel.setBackground(BACKGROUND_COLOR);
        footerPanel.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

        // ===== TOTAL PANEL =====
        JPanel totalPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        totalPanel.setBackground(TOTAL_PANEL_COLOR);
        totalPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(TOTAL_PANEL_COLOR.darker(), 1),
                BorderFactory.createEmptyBorder(10, 15, 10, 15)
        ));

        JLabel totalLabel = new JLabel("TỔNG CỘNG: ");
        totalLabel.setFont(TOTAL_FONT);
        totalLabel.setForeground(Color.WHITE);

        JLabel totalValue = new JLabel("0 ₫");
        totalValue.setFont(TOTAL_FONT);
        totalValue.setForeground(Color.WHITE);
        totalValue.setName("totalValue");

        totalPanel.add(totalLabel);
        totalPanel.add(totalValue);
        totalPanel.add(Box.createHorizontalStrut(50));

        footerPanel.add(totalPanel, BorderLayout.WEST);

        // ===== BUTTON PANEL =====
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 5));
        buttonPanel.setBackground(BACKGROUND_COLOR);

        JButton btnAdd = createStyledButton("➕ Thêm món", BUTTON_COLOR);
        JButton btnUpdate = createStyledButton("✏️ Cập nhật số lượng", UPDATE_BUTTON_COLOR);
        JButton btnClose = createStyledButton("Đóng", new Color(149, 165, 166));

        btnAdd.setPreferredSize(new Dimension(150, 40));
        btnUpdate.setPreferredSize(new Dimension(200, 40));
        btnClose.setPreferredSize(new Dimension(120, 40));

        // Add action listeners
        btnAdd.addActionListener(e -> handleAdd());
        btnUpdate.addActionListener(e -> handleUpdateQty());
        btnClose.addActionListener(e -> dispose());

        buttonPanel.add(btnAdd);
        buttonPanel.add(btnUpdate);
        buttonPanel.add(btnClose);

        footerPanel.add(buttonPanel, BorderLayout.EAST);

        return footerPanel;
    }

    /* ================= STYLED COMPONENTS ================= */

    private JTextField createStyledTextField(int columns) {
        JTextField field = new JTextField(columns);
        field.setFont(REGULAR_FONT);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));
        return field;
    }

    private JSpinner createStyledSpinner() {
        JSpinner spinner = new JSpinner(new SpinnerNumberModel(1, 1, 999, 1));
        spinner.setFont(REGULAR_FONT);
        spinner.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                BorderFactory.createEmptyBorder(5, 5, 5, 5)
        ));
        return spinner;
    }

    private JLabel createFormLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(REGULAR_FONT);
        label.setForeground(new Color(44, 62, 80));
        return label;
    }

    private JButton createStyledButton(String text, Color bgColor) {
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

    /* ================= DATA ================= */

    private void loadItems() {
        tblModel.setRowCount(0);
        for (InvoiceItem it : invoice.getItems()) {
            tblModel.addRow(new Object[]{
                    it.getDishId(),
                    it.getDishName(),
                    it.getQuantity(),
                    it.getUnitPrice(),
                    it.getLineTotal()
            });
        }
        updateTotal();
    }

    private void updateTotal() {
        double total = invoice.getItems().stream()
                .mapToDouble(InvoiceItem::getLineTotal)
                .sum();

        // Find and update total label
        JPanel footer = (JPanel) getContentPane().getComponent(2);
        JPanel totalPanel = (JPanel) footer.getComponent(0);
        for (Component comp : totalPanel.getComponents()) {
            if (comp instanceof JLabel && "totalValue".equals(comp.getName())) {
                ((JLabel) comp).setText(currencyFormat.format(total));
                break;
            }
        }
    }

    private void fillFromSelected() {
        int row = tblItems.getSelectedRow();
        if (row < 0) return;

        txtDishId.setText(tblModel.getValueAt(row, 0).toString());
        txtDishName.setText(tblModel.getValueAt(row, 1).toString());
        spQty.setValue(tblModel.getValueAt(row, 2));

        // Format price for display
        Object priceValue = tblModel.getValueAt(row, 3);
        if (priceValue instanceof Double) {
            txtUnitPrice.setText(String.format("%,.0f", (Double) priceValue));
        } else {
            txtUnitPrice.setText(priceValue.toString());
        }
    }

    /* ================= ACTION HANDLERS ================= */

    private void handleAdd() {
        try {
            String id = txtDishId.getText().trim();
            String name = txtDishName.getText().trim();
            int qty = (int) spQty.getValue();
            String priceText = txtUnitPrice.getText().trim().replace(",", "").replace(".", "");

            // Validation
            if (id.isEmpty() || name.isEmpty() || priceText.isEmpty()) {
                showErrorMessage("Vui lòng nhập đầy đủ thông tin món ăn!");
                return;
            }

            double price = Double.parseDouble(priceText);
            if (price <= 0) {
                showErrorMessage("Đơn giá phải lớn hơn 0!");
                return;
            }

            if (qty <= 0) {
                showErrorMessage("Số lượng phải lớn hơn 0!");
                return;
            }

            // Check if item already exists
            boolean exists = invoice.getItems().stream()
                    .anyMatch(item -> item.getDishId().equalsIgnoreCase(id));

            if (exists) {
                int choice = JOptionPane.showConfirmDialog(this,
                        "<html>Món ăn này đã có trong hóa đơn.<br>Bạn có muốn cập nhật số lượng không?</html>",
                        "Món ăn đã tồn tại",
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.QUESTION_MESSAGE);

                if (choice == JOptionPane.YES_OPTION) {
                    // Update quantity
                    invoice.getItems().removeIf(item -> item.getDishId().equalsIgnoreCase(id));
                } else {
                    return;
                }
            }

            InvoiceItem item = new InvoiceItem(id, name, qty, price);
            invoiceManager.addItem(invoice.getId(), item);

            loadItems();
            clearForm();

            showSuccessMessage("Đã thêm món ăn thành công!");

        } catch (NumberFormatException ex) {
            showErrorMessage("Đơn giá không hợp lệ! Vui lòng nhập số.");
        } catch (Exception ex) {
            showErrorMessage("Lỗi: " + ex.getMessage());
        }
    }

    private void handleUpdateQty() {
        int row = tblItems.getSelectedRow();
        if (row < 0) {
            showWarningMessage("Vui lòng chọn một món ăn để cập nhật!");
            return;
        }

        try {
            String dishId = tblModel.getValueAt(row, 0).toString();
            int newQty = (int) spQty.getValue();

            if (newQty <= 0) {
                showErrorMessage("Số lượng phải lớn hơn 0!");
                return;
            }

            // Remove old item
            invoice.getItems().removeIf(i -> i.getDishId().equalsIgnoreCase(dishId));

            // Parse price (remove formatting)
            String priceText = txtUnitPrice.getText().trim().replace(",", "").replace(".", "");
            double price = Double.parseDouble(priceText);

            // Add updated item
            invoice.getItems().add(new InvoiceItem(
                    dishId,
                    txtDishName.getText(),
                    newQty,
                    price
            ));

            invoiceManager.save();
            loadItems();
            clearForm();

            showSuccessMessage("Đã cập nhật số lượng thành công!");

        } catch (NumberFormatException ex) {
            showErrorMessage("Đơn giá không hợp lệ!");
        } catch (Exception ex) {
            showErrorMessage("Lỗi: " + ex.getMessage());
        }
    }

    private void clearForm() {
        txtDishId.setText("");
        txtDishName.setText("");
        spQty.setValue(1);
        txtUnitPrice.setText("");
        tblItems.clearSelection();
    }

    /* ================= HELPER METHODS ================= */

    private void showSuccessMessage(String message) {
        JOptionPane.showMessageDialog(this,
                "<html><b>✅ Thành công!</b><br>" + message + "</html>",
                "Thông báo",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private void showErrorMessage(String message) {
        JOptionPane.showMessageDialog(this,
                "<html><b>❌ Lỗi!</b><br>" + message + "</html>",
                "Lỗi",
                JOptionPane.ERROR_MESSAGE);
    }

    private void showWarningMessage(String message) {
        JOptionPane.showMessageDialog(this,
                "<html><b>⚠️ Cảnh báo!</b><br>" + message + "</html>",
                "Cảnh báo",
                JOptionPane.WARNING_MESSAGE);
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