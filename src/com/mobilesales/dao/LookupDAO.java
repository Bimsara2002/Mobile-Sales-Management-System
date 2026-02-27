package com.mobilesales.dao;

import com.mobilesales.db.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class LookupDAO {

    public static class ComboItem {
        public int id;
        public String text;
        public ComboItem(int id, String text) { this.id = id; this.text = text; }
        public String toString() { return text; } // shows in combo
    }

    public List<ComboItem> getCustomers() throws Exception {
        List<ComboItem> list = new ArrayList<>();
        String sql = "SELECT customer_id, name, phone FROM customer ORDER BY name";
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                int id = rs.getInt("customer_id");
                String t = rs.getString("name") + " (" + rs.getString("phone") + ")";
                list.add(new ComboItem(id, t));
            }
        }
        return list;
    }

    public List<ComboItem> getActiveProducts() throws Exception {
        List<ComboItem> list = new ArrayList<>();
        String sql = "SELECT product_id, brand, model, stock_qty FROM product WHERE status='ACTIVE' ORDER BY brand, model";
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                int id = rs.getInt("product_id");
                String t = rs.getString("brand") + " " + rs.getString("model") +
                        " | Stock: " + rs.getInt("stock_qty");
                list.add(new ComboItem(id, t));
            }
        }
        return list;
    }

    public double getProductPrice(int productId) throws Exception {
        String sql = "SELECT price FROM product WHERE product_id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, productId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) throw new Exception("Product not found");
                return rs.getDouble("price");
            }
        }
    }
}