package app.model;

import java.time.LocalDate;

public class DailyStatistic {

    private LocalDate date;
    private int totalInvoices;
    private int paidInvoices;
    private int cancelledInvoices;
    private double revenue;

    public DailyStatistic(LocalDate date,
                          int totalInvoices,
                          int paidInvoices,
                          int cancelledInvoices,
                          double revenue) {
        this.date = date;
        this.totalInvoices = totalInvoices;
        this.paidInvoices = paidInvoices;
        this.cancelledInvoices = cancelledInvoices;
        this.revenue = revenue;
    }

    public LocalDate getDate() {
        return date;
    }

    public int getTotalInvoices() {
        return totalInvoices;
    }

    public int getPaidInvoices() {
        return paidInvoices;
    }

    public int getCancelledInvoices() {
        return cancelledInvoices;
    }

    public double getRevenue() {
        return revenue;
    }
}
