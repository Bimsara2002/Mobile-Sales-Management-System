package com.mobilesales.dao;

import com.mobilesales.db.DBConnection;
import com.mobilesales.model.Product;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProductDAO {

    public boolean addProduct(Product p) throws SQLException {
        String sql = "INSERT INTO product (brand, model, price, stock_qty, status) VALUES (?,?,?,?,?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, p.getBrand());
            ps.setString(2, p.getModel());
            ps.setDouble(3, p.getPrice());
            ps.setInt(4, p.getStockQty());
            ps.setString(5, p.getStatus());

            return ps.executeUpdate() > 0;
        }
    }

    public boolean updateProduct(Product p) throws SQLException {
        String sql = "UPDATE product SET brand=?, model=?, price=?, stock_qty=?, status=? WHERE product_id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, p.getBrand());
            ps.setString(2, p.getModel());
            ps.setDouble(3, p.getPrice());
            ps.setInt(4, p.getStockQty());
            ps.setString(5, p.getStatus());
            ps.setInt(6, p.getProductId());

            return ps.executeUpdate() > 0;
        }
    }

    public boolean deleteProduct(int productId) throws SQLException {
        String sql = "DELETE FROM product WHERE product_id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, productId);
            return ps.executeUpdate() > 0;
        }
    }

    public List<Product> getAllProducts() throws SQLException {
        String sql = "SELECT product_id, brand, model, price, stock_qty, status FROM product ORDER BY product_id DESC";
        List<Product> list = new ArrayList<>();

        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                Product p = new Product(
                        rs.getInt("product_id"),
                        rs.getString("brand"),
                        rs.getString("model"),
                        rs.getDouble("price"),
                        rs.getInt("stock_qty"),
                        rs.getString("status")
                );
                list.add(p);
            }
        }
        return list;
    }

    public List<Product> searchProducts(String keyword) throws SQLException {
        String sql = "SELECT product_id, brand, model, price, stock_qty, status " +
                "FROM product WHERE brand LIKE ? OR model LIKE ? ORDER BY product_id DESC";
        List<Product> list = new ArrayList<>();

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            String k = "%" + keyword + "%";
            ps.setString(1, k);
            ps.setString(2, k);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Product p = new Product(
                            rs.getInt("product_id"),
                            rs.getString("brand"),
                            rs.getString("model"),
                            rs.getDouble("price"),
                            rs.getInt("stock_qty"),
                            rs.getString("status")
                    );
                    list.add(p);
                }
            }
        }
        return list;
    }
}