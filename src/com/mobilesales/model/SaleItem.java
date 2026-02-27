package com.mobilesales.model;

public class SaleItem {
    private int productId;
    private String brand;
    private String model;
    private double unitPrice;
    private int qty;

    public SaleItem() {}

    public SaleItem(int productId, String brand, String model, double unitPrice, int qty) {
        this.productId = productId;
        this.brand = brand;
        this.model = model;
        this.unitPrice = unitPrice;
        this.qty = qty;
    }

    public int getProductId() { return productId; }
    public void setProductId(int productId) { this.productId = productId; }

    public String getBrand() { return brand; }
    public void setBrand(String brand) { this.brand = brand; }

    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }

    public double getUnitPrice() { return unitPrice; }
    public void setUnitPrice(double unitPrice) { this.unitPrice = unitPrice; }

    public int getQty() { return qty; }
    public void setQty(int qty) { this.qty = qty; }

    public double getLineTotal() { return unitPrice * qty; }
}