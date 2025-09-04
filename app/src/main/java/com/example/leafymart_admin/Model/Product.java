package com.example.leafymart_admin.Model;

public class Product {
    private int id;
    private String name;
    private double price;
    private String imageUrl;
    private String category;
    private String description;
    private int totalItem;
    private int sold;
    private int available;
    private int adminId;

    public Product(int id, String name, double price, String imageUrl,
                   String category, String description,
                   int totalItem, int sold, int available, int adminId) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.imageUrl = imageUrl;
        this.category = category;
        this.description = description;
        this.totalItem = totalItem;
        this.sold = sold;
        this.available = available;
        this.adminId = adminId;
    }

    // ✅ Getters
    public int getId() { return id; }
    public String getName() { return name; }
    public double getPrice() { return price; }
    public String getImageUrl() { return imageUrl; }
    public String getCategory() { return category; }
    public String getDescription() { return description; }
    public int getTotalItem() { return totalItem; }
    public int getSold() { return sold; }
    public int getAvailable() { return available; }
    public int getAdminId() { return adminId; }

    // ✅ Setters
    public void setName(String name) { this.name = name; }
    public void setPrice(double price) { this.price = price; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    public void setCategory(String category) { this.category = category; }
    public void setDescription(String description) { this.description = description; }
    public void setTotalItem(int totalItem) { this.totalItem = totalItem; }
    public void setSold(int sold) { this.sold = sold; }
    public void setAvailable(int available) { this.available = available; }
}
