package com.mobilesales.dao;

import com.mobilesales.db.DBConnection;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ReportDAO {

    public static class MonthlyRow {
        public int saleId;
        public Timestamp saleDate;
        public String customerName;
        public String paymentType;
        public double discount;
        public double net;

        public MonthlyRow(int saleId, Timestamp saleDate, String customerName,
                          String paymentType, double discount, double net) {
            this.saleId = saleId;
            this.saleDate = saleDate;
            this.customerName = customerName;
            this.paymentType = paymentType;
            this.discount = discount;
            this.net = net;
        }
    }

    public List<MonthlyRow> getMonthlySales(LocalDate from, LocalDate to) throws Exception {

        String sql =
                "SELECT s.sale_id, s.sale_date, c.name AS customer_name, s.payment_type, " +
                "       s.discount, s.net_amount " +
                "FROM sales s " +
                "JOIN customer c ON c.customer_id = s.customer_id " +
                "WHERE s.sale_date >= ? " +
                "  AND s.sale_date < DATE_ADD(?, INTERVAL 1 DAY) " +
                "ORDER BY s.sale_id DESC";

        List<MonthlyRow> list = new ArrayList<>();

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setDate(1, Date.valueOf(from));
            ps.setDate(2, Date.valueOf(to));

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new MonthlyRow(
                            rs.getInt("sale_id"),
                            rs.getTimestamp("sale_date"),
                            rs.getString("customer_name"),
                            rs.getString("payment_type"),
                            rs.getDouble("discount"),
                            rs.getDouble("net_amount")
                    ));
                }
            }
        }
        return list;
    }
}