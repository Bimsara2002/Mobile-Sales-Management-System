package com.mobilesales.dao;

import com.mobilesales.db.DBConnection;
import com.mobilesales.model.Sale;
import com.mobilesales.model.SaleItem;

import java.sql.*;

public class SalesDAO {

    public int saveSale(Sale sale) throws Exception {

        final String insertSale =
                "INSERT INTO sales (customer_id, payment_type, total_amount, discount, net_amount, note, sale_date) " +
                "VALUES (?,?,?,?,?,?, NOW())";

        final String insertItem =
                "INSERT INTO sales_item (sale_id, product_id, qty, unit_price, line_total) " +
                "VALUES (?,?,?,?,?)";

        final String checkStock =
                "SELECT stock_qty FROM product WHERE product_id=?";

        final String updateStock =
                "UPDATE product SET stock_qty = stock_qty - ? " +
                "WHERE product_id = ? AND stock_qty >= ?";

        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);

            try {
                int saleId;

                // Insert sale header
                try (PreparedStatement ps = con.prepareStatement(insertSale, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1, sale.getCustomerId());
                    ps.setString(2, sale.getPaymentType());
                    ps.setDouble(3, sale.getTotalAmount());
                    ps.setDouble(4, sale.getDiscount());
                    ps.setDouble(5, sale.getNetAmount());
                    ps.setString(6, sale.getNote());
                    ps.executeUpdate();

                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        if (!rs.next()) throw new Exception("Failed to generate Invoice ID");
                        saleId = rs.getInt(1);
                    }
                }

                //  For each item
                for (SaleItem item : sale.getItems()) {

                    // Check stock (optional but gives better message)
                    int currentStock = -1;
                    try (PreparedStatement psCheck = con.prepareStatement(checkStock)) {
                        psCheck.setInt(1, item.getProductId());
                        try (ResultSet rs = psCheck.executeQuery()) {
                            if (rs.next()) currentStock = rs.getInt("stock_qty");
                            else throw new Exception("Product not found. ID: " + item.getProductId());
                        }
                    }

                    if (item.getQty() > currentStock) {
                        throw new Exception("Not enough stock for Product ID: " + item.getProductId() +
                                " | Available: " + currentStock + " | Requested: " + item.getQty());
                    }

                    //  Update stock safely
                    try (PreparedStatement psStock = con.prepareStatement(updateStock)) {
                        psStock.setInt(1, item.getQty());
                        psStock.setInt(2, item.getProductId());
                        psStock.setInt(3, item.getQty());

                        int updated = psStock.executeUpdate();
                        if (updated == 0) {
                            throw new Exception("Stock update failed for Product ID: " + item.getProductId());
                        }
                    }

                    //  Insert item
                    try (PreparedStatement psItem = con.prepareStatement(insertItem)) {
                        psItem.setInt(1, saleId);
                        psItem.setInt(2, item.getProductId());
                        psItem.setInt(3, item.getQty());
                        psItem.setDouble(4, item.getUnitPrice());
                        psItem.setDouble(5, item.getLineTotal());
                        psItem.executeUpdate();
                    }
                }

                con.commit();
                return saleId;

            } catch (Exception ex) {
                con.rollback();
                throw ex;
            } finally {
                con.setAutoCommit(true);
            }
        }
    }
}