package app.model;

import app.model.enums.DishStatus;

public class Dish {
    private String id;
    private String name;
    private String category;
    private double price;
    private DishStatus status;

    public Dish(String id, String name, String category, double price, DishStatus status) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.price = price;
        this.status = status;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getCategory() { return category; }
    public double getPrice() { return price; }
    public DishStatus getStatus() { return status; }

    public void setName(String name) { this.name = name; }
    public void setCategory(String category) { this.category = category; }
    public void setPrice(double price) { this.price = price; }
    public void setStatus(DishStatus status) { this.status = status; }
}
