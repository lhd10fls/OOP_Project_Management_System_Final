package app.service;

import app.io.CsvUtil;
import app.io.DataPaths;
import app.model.Invoice;
import app.model.InvoiceItem;
import app.model.enums.InvoiceStatus;
import app.model.enums.TableStatus;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class InvoiceManager {

    private final List<Invoice> invoices = new ArrayList<>();
    private final DishManager dishManager;
    private final TableManager tableManager;

    private static final String HEADER =
            "id,tableId,createdAt,discount,status,staffId,staffName,items";

    public InvoiceManager(DishManager dishManager, TableManager tableManager) {
        this.dishManager = dishManager;
        this.tableManager = tableManager;
        CsvUtil.ensureFile(DataPaths.INVOICE_CSV, HEADER);
        load();
    }

    /* ===== LOAD / SAVE ===== */

    public void load() {
        invoices.clear();
        for (String[] r : CsvUtil.readAll(DataPaths.INVOICE_CSV)) {
            if (r.length < 6) continue;

            Invoice inv = new Invoice(
                    r[0],
                    r[1],
                    LocalDateTime.parse(r[2]),
                    Double.parseDouble(r[3]),
                    InvoiceStatus.valueOf(r[4])
            );

            if (r.length >= 8) {
                inv.setStaff(r[5], r[6]);
                inv.getItems().addAll(InvoiceItem.listFromString(r[7]));
            } else {
                inv.getItems().addAll(InvoiceItem.listFromString(r[5]));
            }

            invoices.add(inv);
        }
    }

    public void save() {
        List<String[]> rows = new ArrayList<>();
        for (Invoice inv : invoices) {
            rows.add(new String[]{
                    inv.getId(),
                    inv.getTableId(),
                    inv.getCreatedAt().toString(),
                    String.valueOf(inv.getDiscount()),
                    inv.getStatus().name(),
                    inv.getStaffId(),
                    inv.getStaffName(),
                    InvoiceItem.listToString(inv.getItems())
            });
        }
        CsvUtil.writeAll(DataPaths.INVOICE_CSV, HEADER, rows);
    }

    /* ===== BASIC ===== */

    public List<Invoice> getAll() {
        return invoices;
    }

    public Invoice findById(String id) {
        return invoices.stream()
                .filter(i -> i.getId().equalsIgnoreCase(id))
                .findFirst()
                .orElse(null);
    }

    /* ===== BUSINESS ===== */

    public void addItem(String invoiceId, InvoiceItem item) {
        Invoice inv = findById(invoiceId);
        if (inv == null) throw new RuntimeException("Không tìm thấy hóa đơn");
        inv.getItems().add(item);
        save();
    }

    public void pay(String invoiceId, String staffId, String staffName) {
        Invoice inv = findById(invoiceId);
        inv.setStatus(InvoiceStatus.PAID);
        inv.setStaff(staffId, staffName);
        save();
    }

    public void cancel(String invoiceId) {
        Invoice inv = findById(invoiceId);
        inv.setStatus(InvoiceStatus.CANCELLED);
        save();
    }

    public void delete(String invoiceId) {
        invoices.removeIf(i -> i.getId().equalsIgnoreCase(invoiceId));
        save();
    }

    public Invoice create(int tableId) {
        return null;
    }
}
