package app.model;

import java.util.*;
import java.util.stream.Collectors;

public class InvoiceItem {

    private String dishId;
    private String dishName;
    private int quantity;
    private double unitPrice;

    public InvoiceItem(String dishId, String dishName, int quantity, double unitPrice) {
        this.dishId = dishId;
        this.dishName = dishName;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
    }

    /* ===== GETTER ===== */

    public String getDishId() {
        return dishId;
    }

    public String getDishName() {
        return dishName;
    }

    public int getQuantity() {
        return quantity;
    }

    public double getUnitPrice() {
        return unitPrice;
    }

    public double getLineTotal() {
        return quantity * unitPrice;
    }

    /* ===== SETTER ===== */

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    /* ===== CSV SUPPORT ===== */

    public static String listToString(List<InvoiceItem> items) {
        return items.stream()
                .map(i -> i.dishId + "|" + i.dishName + "|" + i.quantity + "|" + i.unitPrice)
                .collect(Collectors.joining(";"));
    }

    public static List<InvoiceItem> listFromString(String raw) {
        List<InvoiceItem> list = new ArrayList<>();
        if (raw == null || raw.isBlank()) return list;

        String[] parts = raw.split(";");
        for (String p : parts) {
            String[] f = p.split("\\|");
            list.add(new InvoiceItem(
                    f[0],
                    f[1],
                    Integer.parseInt(f[2]),
                    Double.parseDouble(f[3])
            ));
        }
        return list;
    }
}
