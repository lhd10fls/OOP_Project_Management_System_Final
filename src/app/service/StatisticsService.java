package app.service;

import app.model.DailyStatistic;
import app.model.Invoice;
import app.model.enums.InvoiceStatus;

import java.time.LocalDate;
import java.util.List;

public class StatisticsService {

    private final InvoiceManager invoiceManager;

    public StatisticsService(InvoiceManager invoiceManager) {
        this.invoiceManager = invoiceManager;
    }

    public DailyStatistic statisticByDate(LocalDate date) {

        List<Invoice> invoices = invoiceManager.getAll();

        int total = 0;
        int paid = 0;
        int cancelled = 0;
        double revenue = 0;

        for (Invoice inv : invoices) {
            if (!inv.getCreatedAt().toLocalDate().equals(date)) continue;

            total++;

            if (inv.getStatus() == InvoiceStatus.PAID) {
                paid++;
                revenue += inv.getTotal();
            } else if (inv.getStatus() == InvoiceStatus.CANCELLED) {
                cancelled++;
            }
        }

        return new DailyStatistic(
                date,
                total,
                paid,
                cancelled,
                revenue
        );
    }
}
