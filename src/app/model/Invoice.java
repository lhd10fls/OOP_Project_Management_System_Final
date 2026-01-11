package app.model;

import app.model.enums.InvoiceStatus;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Invoice {

    private String id;
    private String tableId;
    private LocalDateTime createdAt;
    private double discount;
    private InvoiceStatus status;

    private String staffId;
    private String staffName;

    private final List<InvoiceItem> items = new ArrayList<>();

    public Invoice(String id, String tableId, LocalDateTime createdAt,
                   double discount, InvoiceStatus status) {
        this.id = id;
        this.tableId = tableId;
        this.createdAt = createdAt;
        this.discount = discount;
        this.status = status;
    }

    /* ===== GETTER ===== */

    public String getId() {
        return id;
    }

    public String getTableId() {
        return tableId;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public double getDiscount() {
        return discount;
    }

    public InvoiceStatus getStatus() {
        return status;
    }

    public String getStaffId() {
        return staffId;
    }

    public String getStaffName() {
        return staffName;
    }

    public List<InvoiceItem> getItems() {
        return items;
    }

    public double getTotal() {
        double sum = 0;
        for (InvoiceItem i : items) {
            sum += i.getLineTotal();
        }
        return sum - discount;
    }

    /* ===== SETTER ===== */

    public void setStatus(InvoiceStatus status) {
        this.status = status;
    }

    public void setStaff(String staffId, String staffName) {
        this.staffId = staffId;
        this.staffName = staffName;
    }
}
