package com.mobilesales.ui;

import com.mobilesales.dao.DashboardDAO;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class DashboardPanel extends JPanel {

    private JLabel lblStock, lblSold, lblLow, lblRevenue;

    private DefaultTableModel recentModel;
    private DefaultTableModel lowModel;

    private final DashboardDAO dao = new DashboardDAO();

    public DashboardPanel() {
        setLayout(new BorderLayout(0, 18));
        setOpaque(false);
        setBorder(new EmptyBorder(0,0,0,0));

        add(createStatsRow(), BorderLayout.NORTH);
        add(createTableSection(), BorderLayout.CENTER);

        loadData();
    }

    // STAT CARDS
    
    private JPanel createStatsRow() {
        JPanel stats = new JPanel(new GridLayout(1,4,20,20));
        stats.setOpaque(false);

        lblStock = new JLabel("0");
        lblSold = new JLabel("0");
        lblLow = new JLabel("0");
        lblRevenue = new JLabel("LKR 0");

        stats.add(statCard("Available Stock", lblStock, new Color(37, 99, 235)));
        stats.add(statCard("Sold Today", lblSold, new Color(16, 185, 129)));
        stats.add(statCard("Low Stock", lblLow, new Color(245, 158, 11)));
        stats.add(statCard("Monthly Revenue", lblRevenue, new Color(139, 92, 246)));

        return stats;
    }

    private JPanel statCard(String title, JLabel valueLabel, Color barColor) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createLineBorder(new Color(226,232,240)));

        JPanel left = new JPanel();
        left.setBackground(barColor);
        left.setPreferredSize(new Dimension(6, 10));

        JPanel content = new JPanel();
        content.setBackground(Color.WHITE);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBorder(new EmptyBorder(16,16,16,16));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setForeground(new Color(107,114,128));
        titleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        valueLabel.setForeground(new Color(17,24,39));

        content.add(titleLabel);
        content.add(Box.createVerticalStrut(10));
        content.add(valueLabel);

        card.add(left, BorderLayout.WEST);
        card.add(content, BorderLayout.CENTER);

        return card;
    }

   
    // TABLE SECTION
    
    private JPanel createTableSection() {

        JPanel container = new JPanel(new BorderLayout());
        container.setBackground(Color.WHITE);
        container.setBorder(BorderFactory.createLineBorder(new Color(226,232,240)));

        JLabel title = new JLabel("Dashboard Details");
        title.setFont(new Font("Segoe UI", Font.BOLD, 16));
        title.setBorder(new EmptyBorder(14,14,10,10));

        container.add(title, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("Segoe UI", Font.PLAIN, 13));


        // Recent Sales Table

        recentModel = new DefaultTableModel(
                new String[]{"Invoice", "Customer", "Date", "Net", "Payment"}, 0
        ) {
            public boolean isCellEditable(int r, int c) { return false; }
        };

        JTable recentTable = new JTable(recentModel);
        styleTable(recentTable);

        tabs.addTab("Recent Sales", new JScrollPane(recentTable));


        // Low Stock Table

        lowModel = new DefaultTableModel(
                new String[]{"Product ID", "Brand", "Model", "Stock"}, 0
        ) {
            public boolean isCellEditable(int r, int c) { return false; }
        };

        JTable lowTable = new JTable(lowModel);
        styleTable(lowTable);

        tabs.addTab("Low Stock Items", new JScrollPane(lowTable));

        container.add(tabs, BorderLayout.CENTER);


        // Bottom Refresh Button

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottom.setBackground(Color.WHITE);

        JButton btnRefresh = new JButton("Refresh");
        btnRefresh.setFocusPainted(false);
        btnRefresh.addActionListener(e -> loadData());

        bottom.add(btnRefresh);

        container.add(bottom, BorderLayout.SOUTH);

        return container;
    }

    private void styleTable(JTable table) {
        table.setRowHeight(30);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        table.getTableHeader().setBackground(new Color(241,245,249));
    }

    public void loadData() {
        try {
            lblStock.setText(String.valueOf(dao.getAvailableStock()));
            lblSold.setText(String.valueOf(dao.getSoldTodayQty()));
            lblLow.setText(String.valueOf(dao.getLowStockCount(5)));
            lblRevenue.setText(String.format("LKR %.2f", dao.getMonthlyRevenue()));

            // Recent Sales
            recentModel.setRowCount(0);
            for (DashboardDAO.RecentSaleRow r : dao.getRecentSales(10)) {
                recentModel.addRow(new Object[]{
                        r.invoice, r.customer, r.date, r.net, r.pay
                });
            }

            // Low Stock Items
            lowModel.setRowCount(0);
            for (DashboardDAO.LowStockRow p : dao.getLowStockProducts(5)) {
                lowModel.addRow(new Object[]{
                        p.productId, p.brand, p.model, p.stock
                });
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    e.getMessage(),
                    "Dashboard Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}