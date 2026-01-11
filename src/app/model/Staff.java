package app.model;

public class Staff {
    private String id;
    private String fullName;
    private String phone;
    private String position;

    public Staff(String id, String fullName, String phone, String position) {
        this.id = id;
        this.fullName = fullName;
        this.phone = phone;
        this.position = position;
    }

    // ===== GETTER =====
    public String getId() {
        return id;
    }

    public String getFullName() {
        return fullName;
    }

    public String getPhone() {
        return phone;
    }

    public String getPosition() {
        return position;
    }

    // ===== SETTER =====
    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public void setPosition(String position) {
        this.position = position;
    }

    @Override
    public String toString() {
        return fullName; // hoặc: id + " - " + fullName
    }
}
