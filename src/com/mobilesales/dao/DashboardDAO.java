package com.mobilesales.dao;

import com.mobilesales.db.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DashboardDAO {

    public int getAvailableStock() throws Exception {
        String sql = "SELECT COALESCE(SUM(stock_qty),0) AS total FROM product WHERE status='ACTIVE'";
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            rs.next();
            return rs.getInt("total");
        }
    }

    public int getLowStockCount(int threshold) throws Exception {
        String sql = "SELECT COUNT(*) AS c FROM product WHERE status='ACTIVE' AND stock_qty <= ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, threshold);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt("c");
            }
        }
    }

    public int getSoldTodayQty() throws Exception {
        String sql = "SELECT COALESCE(SUM(si.qty),0) AS q " +
                "FROM sales_item si " +
                "JOIN sales s ON s.sale_id = si.sale_id " +
                "WHERE DATE(s.sale_date) = CURDATE()";
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            rs.next();
            return rs.getInt("q");
        }
    }

    public double getMonthlyRevenue() throws Exception {
        String sql = "SELECT COALESCE(SUM(net_amount),0) AS rev " +
                "FROM sales " +
                "WHERE YEAR(sale_date)=YEAR(CURDATE()) AND MONTH(sale_date)=MONTH(CURDATE())";
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            rs.next();
            return rs.getDouble("rev");
        }
    }


    // Low Stock List

    public static class LowStockRow {
        public int productId;
        public String brand;
        public String model;
        public int stock;

        public LowStockRow(int productId, String brand, String model, int stock) {
            this.productId = productId;
            this.brand = brand;
            this.model = model;
            this.stock = stock;
        }
    }

    public List<LowStockRow> getLowStockProducts(int threshold) throws Exception {
        String sql = "SELECT product_id, brand, model, stock_qty " +
                "FROM product " +
                "WHERE status='ACTIVE' AND stock_qty <= ? " +
                "ORDER BY stock_qty ASC, brand, model";

        List<LowStockRow> list = new ArrayList<>();

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, threshold);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new LowStockRow(
                            rs.getInt("product_id"),
                            rs.getString("brand"),
                            rs.getString("model"),
                            rs.getInt("stock_qty")
                    ));
                }
            }
        }
        return list;
    }

    // Recent Sales

    public static class RecentSaleRow {
        public String invoice;
        public String customer;
        public String date;
        public double net;
        public String pay;

        public RecentSaleRow(String invoice, String customer, String date, double net, String pay) {
            this.invoice = invoice;
            this.customer = customer;
            this.date = date;
            this.net = net;
            this.pay = pay;
        }
    }

    public List<RecentSaleRow> getRecentSales(int limit) throws Exception {
        String sql = "SELECT s.sale_id, c.name, s.sale_date, s.net_amount, s.payment_type " +
                "FROM sales s JOIN customer c ON c.customer_id = s.customer_id " +
                "ORDER BY s.sale_id DESC LIMIT ?";

        List<RecentSaleRow> list = new ArrayList<>();

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, limit);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new RecentSaleRow(
                            "INV-" + String.format("%05d", rs.getInt("sale_id")),
                            rs.getString("name"),
                            rs.getString("sale_date"),
                            rs.getDouble("net_amount"),
                            rs.getString("payment_type")
                    ));
                }
            }
        }
        return list;
    }
}