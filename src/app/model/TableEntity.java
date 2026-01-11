package app.model;

import app.model.enums.TableStatus;

public class TableEntity {
    private String id;
    private int seats;
    private TableStatus status;

    public TableEntity(String id, int seats, TableStatus status) {
        this.id = id;
        this.seats = seats;
        this.status = status;
    }

    public String getId() { return id; }
    public int getSeats() { return seats; }
    public TableStatus getStatus() { return status; }

    public void setSeats(int seats) { this.seats = seats; }
    public void setStatus(TableStatus status) { this.status = status; }
}
