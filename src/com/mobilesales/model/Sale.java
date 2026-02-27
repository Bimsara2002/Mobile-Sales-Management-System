package com.mobilesales.model;

import java.util.ArrayList;
import java.util.List;

public class Sale {
    private int customerId;
    private String paymentType;
    private double totalAmount;
    private double discount;
    private double netAmount;
    private String note;

    private List<SaleItem> items = new ArrayList<>();

    public int getCustomerId() { return customerId; }
    public void setCustomerId(int customerId) { this.customerId = customerId; }

    public String getPaymentType() { return paymentType; }
    public void setPaymentType(String paymentType) { this.paymentType = paymentType; }

    public double getTotalAmount() { return totalAmount; }
    public void setTotalAmount(double totalAmount) { this.totalAmount = totalAmount; }

    public double getDiscount() { return discount; }
    public void setDiscount(double discount) { this.discount = discount; }

    public double getNetAmount() { return netAmount; }
    public void setNetAmount(double netAmount) { this.netAmount = netAmount; }

    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }

    public List<SaleItem> getItems() { return items; }
    public void setItems(List<SaleItem> items) { this.items = items; }
}