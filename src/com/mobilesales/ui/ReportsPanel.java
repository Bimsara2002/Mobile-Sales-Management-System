package com.mobilesales.ui;

import com.mobilesales.dao.ReportDAO;
import com.mobilesales.report.ReportService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;

public class ReportsPanel extends JPanel {

    private JSpinner spFrom;
    private JSpinner spTo;

    private JTable tbl;
    private DefaultTableModel model;

    private JLabel lblSummary;

    private final ReportService reportService = new ReportService();
    private final ReportDAO reportDAO = new ReportDAO();

    private final SimpleDateFormat sdfTable = new SimpleDateFormat("yyyy-MM-dd HH:mm");

    
    private Timer autoTimer;

    //  remember last filter range
    private LocalDate lastFrom;
    private LocalDate lastTo;

    public ReportsPanel() {
        setLayout(new BorderLayout(12, 12));
        setBackground(new Color(241, 245, 249));
        setBorder(new EmptyBorder(14, 14, 14, 14));

        add(createHeader(), BorderLayout.NORTH);
        add(createBody(), BorderLayout.CENTER);

        
        startAutoRefresh();
    }

    
    public void refreshIfLastRange() {
        if (lastFrom != null && lastTo != null) {
            loadDetailsSilent();
        }
    }

    private JPanel createHeader() {
        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);

        JLabel title = new JLabel("Reports");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));

        JLabel sub = new JLabel("Generate monthly sales report using date range");
        sub.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        sub.setForeground(new Color(100, 116, 139));

        JPanel left = new JPanel();
        left.setOpaque(false);
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.add(title);
        left.add(sub);

        top.add(left, BorderLayout.WEST);
        return top;
    }

    private JPanel createBody() {
        JPanel body = new JPanel(new BorderLayout(12, 12));
        body.setOpaque(false);

        body.add(createMonthlyCardTop(), BorderLayout.NORTH);
        body.add(createTableCard(), BorderLayout.CENTER);

        return body;
    }

    //  Card always at TOP + little bit up
    private JPanel createMonthlyCardTop() {
        JPanel card = new JPanel();
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(226, 232, 240)),
                new EmptyBorder(14, 14, 14, 14)
        ));
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        //  smaller height so it stays up (buttons clear)
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 210));

        JLabel t = new JLabel("Monthly Sales Report");
        t.setFont(new Font("Segoe UI", Font.BOLD, 16));
        t.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel s = new JLabel("Select date range, filter details, or generate Jasper report");
        s.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        s.setForeground(new Color(100, 116, 139));
        s.setAlignmentX(Component.LEFT_ALIGNMENT);

        card.add(t);
        card.add(Box.createVerticalStrut(3));
        card.add(s);
        card.add(Box.createVerticalStrut(10));

        spFrom = createDateSpinner(todayMinusDays(30));
        spTo = createDateSpinner(new Date());

        card.add(makeLabelCenter("From Date"));
        card.add(spFrom);
        card.add(Box.createVerticalStrut(8));

        card.add(makeLabelCenter("To Date"));
        card.add(spTo);
        card.add(Box.createVerticalStrut(10));

        //  Buttons (full width, clear)
        JPanel btnRow = new JPanel(new GridLayout(1, 2, 12, 0));
        btnRow.setOpaque(false);
        btnRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        btnRow.setPreferredSize(new Dimension(0, 50));

        JButton btnFilter = makeBigButton("Filter (Show Details)", new Color(37, 99, 235));
        btnFilter.addActionListener(e -> loadDetails(btnFilter));

        JButton btnReport = makeBigButton("Generate Report", new Color(16, 185, 129));
        btnReport.addActionListener(e -> generateMonthly(btnReport));

        btnRow.add(btnFilter);
        btnRow.add(btnReport);

        card.add(btnRow);

        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setOpaque(false);
        wrap.add(card, BorderLayout.NORTH);
        return wrap;
    }

    private JPanel createTableCard() {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createLineBorder(new Color(226, 232, 240)));

        model = new DefaultTableModel(new String[]{
                "Invoice", "Date", "Customer", "Payment", "Discount", "Net"
        }, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; } // ✅ not editable
        };

        tbl = new JTable(model);
        tbl.setRowHeight(28);
        tbl.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tbl.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        tbl.getTableHeader().setPreferredSize(new Dimension(0, 30));

        // numeric cols right align
        DefaultTableCellRenderer right = new DefaultTableCellRenderer();
        right.setHorizontalAlignment(SwingConstants.RIGHT);
        tbl.getColumnModel().getColumn(4).setCellRenderer(right);
        tbl.getColumnModel().getColumn(5).setCellRenderer(right);

        JScrollPane sp = new JScrollPane(tbl);
        sp.setBorder(null);

        lblSummary = new JLabel("Select date range and click Filter");
        lblSummary.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblSummary.setBorder(new EmptyBorder(8, 12, 8, 12));
        lblSummary.setForeground(new Color(15, 23, 42));

        card.add(sp, BorderLayout.CENTER);
        card.add(lblSummary, BorderLayout.SOUTH);

        return card;
    }

    // =========================
    // ACTIONS
    // =========================
    private void loadDetails(JButton btn) {
        try {
            btn.setEnabled(false);

            LocalDate from = toLocalDate((Date) spFrom.getValue());
            LocalDate to = toLocalDate((Date) spTo.getValue());

            if (from.isAfter(to)) {
                JOptionPane.showMessageDialog(this, "From Date cannot be after To Date",
                        "Validation", JOptionPane.WARNING_MESSAGE);
                return;
            }

            
            lastFrom = from;
            lastTo = to;

            loadDetailsSilent();

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Load Failed", JOptionPane.ERROR_MESSAGE);
        } finally {
            btn.setEnabled(true);
        }
    }

    private void loadDetailsSilent() {
        try {
            if (lastFrom == null || lastTo == null) return;

            List<ReportDAO.MonthlyRow> rows = reportDAO.getMonthlySales(lastFrom, lastTo);

            model.setRowCount(0);

            double totalNet = 0;
            double totalDiscount = 0;

            for (ReportDAO.MonthlyRow r : rows) {
                totalNet += r.net;
                totalDiscount += r.discount;

                String dateTxt = (r.saleDate == null) ? "" : sdfTable.format(r.saleDate);

                model.addRow(new Object[]{
                        "INV-" + String.format("%05d", r.saleId),
                        dateTxt,
                        r.customerName,
                        r.paymentType,
                        String.format("%,.2f", r.discount),
                        String.format("%,.2f", r.net)
                });
            }

            lblSummary.setText("Count: " + rows.size()
                    + "   |   Total Discount: " + String.format("%,.2f", totalDiscount)
                    + "   |   Total Net: " + String.format("%,.2f", totalNet));

        } catch (Exception ignored) {
            
        }
    }

    private void generateMonthly(JButton btn) {
        try {
            btn.setEnabled(false);

            LocalDate from = toLocalDate((Date) spFrom.getValue());
            LocalDate to = toLocalDate((Date) spTo.getValue());

            if (from.isAfter(to)) {
                JOptionPane.showMessageDialog(this, "From Date cannot be after To Date",
                        "Validation", JOptionPane.WARNING_MESSAGE);
                return;
            }

            
            lastFrom = from;
            lastTo = to;

            reportService.printMonthlySales(from, to);

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Report Error", JOptionPane.ERROR_MESSAGE);
        } finally {
            btn.setEnabled(true);
        }
    }

    // =========================
    // REALTIME TIMER
    // =========================
    private void startAutoRefresh() {
        autoTimer = new Timer(3000, e -> {
            
            if (lastFrom != null && lastTo != null) {
                loadDetailsSilent();
            }
        });
        autoTimer.start();
    }

    // =========================
    // UI HELPERS
    // =========================
    private JLabel makeLabelCenter(String text) {
        JLabel l = new JLabel(text, SwingConstants.CENTER);
        l.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        l.setForeground(new Color(55, 65, 81));
        l.setMaximumSize(new Dimension(Integer.MAX_VALUE, 18));
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    private JSpinner createDateSpinner(Date defaultDate) {
        SpinnerDateModel dm = new SpinnerDateModel(defaultDate, null, null, java.util.Calendar.DAY_OF_MONTH);
        JSpinner sp = new JSpinner(dm);

        JSpinner.DateEditor editor = new JSpinner.DateEditor(sp, "yyyy-MM-dd");
        sp.setEditor(editor);

        sp.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        sp.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        sp.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(203, 213, 225)),
                new EmptyBorder(6, 10, 6, 10)
        ));
        sp.setAlignmentX(Component.LEFT_ALIGNMENT);
        return sp;
    }

    private JButton makeBigButton(String text, Color bg) {
        JButton b = new JButton(text);
        b.setFont(new Font("Segoe UI", Font.BOLD, 14));
        b.setBackground(bg);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setBorder(new EmptyBorder(12, 14, 12, 14));
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.setOpaque(true);
        b.setPreferredSize(new Dimension(0, 50));
        return b;
    }

    private LocalDate toLocalDate(Date d) {
        return d.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }

    private Date todayMinusDays(int days) {
        long ms = System.currentTimeMillis() - (long) days * 24 * 60 * 60 * 1000;
        return new Date(ms);
    }
}