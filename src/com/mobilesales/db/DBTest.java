package com.mobilesales.db;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

public class DBTest {
    public static void main(String[] args) {
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(
                     "SELECT product_id, brand, model, price, stock_qty FROM product")) {

            System.out.println(" Connected to MySQL!");
            while (rs.next()) {
                System.out.println(
                        rs.getInt("product_id") + " | " +
                        rs.getString("brand") + " | " +
                        rs.getString("model") + " | " +
                        rs.getDouble("price") + " | " +
                        rs.getInt("stock_qty")
                );
            }

        } catch (Exception e) {
            System.out.println("DB connection failed");
            e.printStackTrace();
        }
    }
}
