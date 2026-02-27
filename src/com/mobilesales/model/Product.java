package com.mobilesales.model;

public class Product {
    private int productId;
    private String brand;
    private String model;
    private double price;
    private int stockQty;
    private String status;

    public Product() {}

    public Product(int productId, String brand, String model, double price, int stockQty, String status) {
        this.productId = productId;
        this.brand = brand;
        this.model = model;
        this.price = price;
        this.stockQty = stockQty;
        this.status = status;
    }

    public int getProductId() { return productId; }
    public void setProductId(int productId) { this.productId = productId; }

    public String getBrand() { return brand; }
    public void setBrand(String brand) { this.brand = brand; }

    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public int getStockQty() { return stockQty; }
    public void setStockQty(int stockQty) { this.stockQty = stockQty; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}