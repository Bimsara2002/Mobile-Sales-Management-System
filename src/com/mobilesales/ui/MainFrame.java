package com.mobilesales.ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class MainFrame extends JFrame {

    private JPanel pContent;
    private CardLayout cardLayout;
    private JLabel lblPageTitle;

    private DashboardPanel dashboardPanel;
    private ReportsPanel reportsPanel;
    private InvoicePanel invoicePanel;

    public MainFrame() {
        setTitle("Mobile Sales System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        setContentPane(root);

        root.add(createSidebar(), BorderLayout.WEST);
        root.add(createMainArea(), BorderLayout.CENTER);
    }

    private JPanel createSidebar() {
        JPanel sidebar = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                GradientPaint gp = new GradientPaint(
                        0, 0, new Color(30, 41, 59),
                        0, getHeight(), new Color(15, 23, 42)
                );
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
            }
        };

        sidebar.setPreferredSize(new Dimension(280, 800));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(new EmptyBorder(30, 20, 20, 20));

        JLabel logo = new JLabel("MobileSales");
        logo.setForeground(Color.WHITE);
        logo.setFont(new Font("Segoe UI", Font.BOLD, 26));
        logo.setAlignmentX(Component.LEFT_ALIGNMENT);

        sidebar.add(logo);
        sidebar.add(Box.createVerticalStrut(30));

        sidebar.add(createNavButton("Dashboard", "DASHBOARD"));
        sidebar.add(createNavButton("Products", "PRODUCTS"));
        sidebar.add(createNavButton("Customers", "CUSTOMERS"));
        sidebar.add(createNavButton("Sales Invoice", "INVOICE"));
        sidebar.add(createNavButton("Reports", "REPORTS"));

        sidebar.add(Box.createVerticalGlue());

        JLabel footer = new JLabel("© 2026 MobileSales");
        footer.setForeground(new Color(148, 163, 184));
        footer.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        footer.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebar.add(footer);

        return sidebar;
    }

    private JPanel createMainArea() {
        JPanel main = new JPanel(new BorderLayout());
        main.setBackground(new Color(241, 245, 249));

        JPanel topbar = new JPanel(new BorderLayout());
        topbar.setBackground(Color.WHITE);
        topbar.setBorder(new EmptyBorder(15, 20, 15, 20));

        lblPageTitle = new JLabel("Dashboard");
        lblPageTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));

        JButton logout = new JButton("Logout");
        logout.setBackground(new Color(220, 38, 38));
        logout.setForeground(Color.WHITE);
        logout.setFocusPainted(false);
        logout.setBorder(new EmptyBorder(8, 14, 8, 14));
        logout.setCursor(new Cursor(Cursor.HAND_CURSOR));

        logout.addActionListener(e -> {
            new LoginForm().setVisible(true);
            dispose();
        });

        topbar.add(lblPageTitle, BorderLayout.WEST);
        topbar.add(logout, BorderLayout.EAST);

        cardLayout = new CardLayout();
        pContent = new JPanel(cardLayout);
        pContent.setBorder(new EmptyBorder(25, 25, 25, 25));
        pContent.setBackground(new Color(241, 245, 249));

        dashboardPanel = new DashboardPanel();
        reportsPanel = new ReportsPanel();
        invoicePanel = new InvoicePanel();

        pContent.add(dashboardPanel, "DASHBOARD");
        pContent.add(new ProductPanel(), "PRODUCTS");
        pContent.add(new CustomerPanel(), "CUSTOMERS");
        pContent.add(invoicePanel, "INVOICE");
        pContent.add(reportsPanel, "REPORTS");

        main.add(topbar, BorderLayout.NORTH);
        main.add(pContent, BorderLayout.CENTER);

        return main;
    }

    private JButton createNavButton(String text, String cardName) {
        JButton btn = new JButton(text);
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        btn.setForeground(Color.WHITE);
        btn.setBackground(new Color(30, 41, 59));
        btn.setFocusPainted(false);
        btn.setBorder(new EmptyBorder(10, 15, 10, 15));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        btn.addActionListener(e -> {
            lblPageTitle.setText(text);
            cardLayout.show(pContent, cardName);

            if ("DASHBOARD".equals(cardName) && dashboardPanel != null) {
                dashboardPanel.loadData();
            }

            if ("REPORTS".equals(cardName) && reportsPanel != null) {
                reportsPanel.refreshIfLastRange();
            }

            if ("INVOICE".equals(cardName) && invoicePanel != null) {
                invoicePanel.refreshData();
            }
        });

        return btn;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MainFrame().setVisible(true));
    }
}