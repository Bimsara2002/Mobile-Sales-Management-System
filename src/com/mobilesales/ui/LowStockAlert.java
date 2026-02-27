package com.mobilesales.ui;

import com.mobilesales.dao.DashboardDAO;

import javax.swing.*;
import java.util.List;

public class LowStockAlert {

    public static void showIfLowStock(JComponent parent, int threshold) {
        try {
            DashboardDAO dao = new DashboardDAO();
            List<DashboardDAO.LowStockRow> lowList = dao.getLowStockProducts(threshold);

            if (lowList.isEmpty()) return; 

            StringBuilder sb = new StringBuilder();
            sb.append("Low Stock Items (<= ").append(threshold).append(")\n\n");

            for (DashboardDAO.LowStockRow r : lowList) {
                sb.append("• ID: ").append(r.productId)
                  .append("  |  ").append(r.brand).append(" ").append(r.model)
                  .append("  |  Stock: ").append(r.stock)
                  .append("\n");
            }

            JOptionPane.showMessageDialog(parent, sb.toString(),
                    "Low Stock Alert", JOptionPane.WARNING_MESSAGE);

        } catch (Exception e) {
            JOptionPane.showMessageDialog(parent, e.getMessage(),
                    "Low Stock Check Failed", JOptionPane.ERROR_MESSAGE);
        }
    }
}