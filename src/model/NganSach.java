package model;

public class NganSach {
    private int id;
    private int userId;
    private int categoryId;
    private int month;
    private int year;
    private double amount;

    public NganSach(int id, int userId, int categoryId, int month, int year, double amount) {
        this.id = id;
        this.userId = userId;
        this.categoryId = categoryId;
        this.month = month;
        this.year = year;
        this.amount = amount;
    }

    public NganSach(int userId, int categoryId, int month, int year, double amount) {
        this(0, userId, categoryId, month, year, amount);
    }

    // getters + setters
    public int getId() { return id; }
    public int getUserId() { return userId; }
    public int getCategoryId() { return categoryId; }
    public int getMonth() { return month; }
    public int getYear() { return year; }
    public double getAmount() { return amount; }

    public void setAmount(double amount) { this.amount = amount; }
}
