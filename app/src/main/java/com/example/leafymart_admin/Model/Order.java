package com.example.leafymart_admin.Model;

import java.util.List;

public class Order {
    private int id;
    private String userName;
    private String userPhone;
    private List<OrderItem> items;
    private String total;
    private String date;
    private String status;

    public Order(int id, String userName, String userPhone, List<OrderItem> items, String total, String date, String status) {
        this.id = id;
        this.userName = userName;
        this.userPhone = userPhone;
        this.items = items;
        this.total = total;
        this.date = date;
        this.status = status;
    }

    // Getters and setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }

    public String getUserPhone() { return userPhone; }
    public void setUserPhone(String userPhone) { this.userPhone = userPhone; }

    public List<OrderItem> getItems() { return items; }
    public void setItems(List<OrderItem> items) { this.items = items; }

    public String getTotal() { return total; }
    public void setTotal(String total) { this.total = total; }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public static class OrderItem {
        private String name;
        private int quantity;
        private double unitPrice;

        public OrderItem(String name, int quantity, double unitPrice) {
            this.name = name;
            this.quantity = quantity;
            this.unitPrice = unitPrice;
        }

        // Getters and setters
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }

        public int getQuantity() { return quantity; }
        public void setQuantity(int quantity) { this.quantity = quantity; }

        public double getUnitPrice() { return unitPrice; }
        public void setUnitPrice(double unitPrice) { this.unitPrice = unitPrice; }
    }
}