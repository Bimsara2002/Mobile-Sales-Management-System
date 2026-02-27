package com.mobilesales.report;

import com.mobilesales.db.DBConnection;
import net.sf.jasperreports.engine.*;
import net.sf.jasperreports.view.JasperViewer;

import javax.swing.*;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.Date;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

public class ReportService {

    // =========================
    // 1) INVOICE PRINT
    // =========================
    public void printInvoice(int saleId) {
        try (Connection con = DBConnection.getConnection()) {

            // ✅ Source Packages -> report -> invoice.jrxml
            InputStream jrxml = getClass().getResourceAsStream("/report/invoice.jrxml");

            if (jrxml == null) {
                JOptionPane.showMessageDialog(null,
                        "invoice.jrxml not found!\n\nPut it here:\nSource Packages > report > invoice.jrxml",
                        "Report Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            JasperReport report = JasperCompileManager.compileReport(jrxml);

            Map<String, Object> params = new HashMap<>();
            params.put("SALE_ID", saleId);

            // ✅ MUST match JRXML parameter names
            params.put("SHOP_NAME", "BK MOBILE ZONE");
            params.put("PRINT_DATE", new java.util.Date()); // realtime

            JasperPrint print = JasperFillManager.fillReport(report, params, con);

            if (print.getPages() == null || print.getPages().isEmpty()) {
                JOptionPane.showMessageDialog(null,
                        "No data found for Invoice ID: " + saleId,
                        "Invoice",
                        JOptionPane.INFORMATION_MESSAGE);
                return;
            }

            JasperViewer.viewReport(print, false);

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, e.getMessage(), "Report Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // =========================
    // 2) MONTHLY SALES PRINT
    // =========================
    public void printMonthlySales(LocalDate fromDate, LocalDate toDate) {
        try (Connection con = DBConnection.getConnection()) {

            // ✅ Source Packages -> report -> monthly_sales.jrxml
            InputStream jrxml = getClass().getResourceAsStream("/report/monthly_sales.jrxml");

            if (jrxml == null) {
                JOptionPane.showMessageDialog(null,
                        "monthly_sales.jrxml not found!\n\nPut it here:\nSource Packages > report > monthly_sales.jrxml",
                        "Report Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            JasperReport report = JasperCompileManager.compileReport(jrxml);

            Map<String, Object> params = new HashMap<>();
            params.put("FROM_DATE", Date.valueOf(fromDate));
            params.put("TO_DATE", Date.valueOf(toDate));
            params.put("SHOP_NAME", "BK MOBILE ZONE");
            params.put("PRINT_DATE", new java.util.Date()); // realtime

            JasperPrint print = JasperFillManager.fillReport(report, params, con);

            if (print.getPages() == null || print.getPages().isEmpty()) {
                JOptionPane.showMessageDialog(null,
                        "No sales found for selected date range.",
                        "Monthly Sales",
                        JOptionPane.INFORMATION_MESSAGE);
                return;
            }

            JasperViewer.viewReport(print, false);

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, e.getMessage(), "Report Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}