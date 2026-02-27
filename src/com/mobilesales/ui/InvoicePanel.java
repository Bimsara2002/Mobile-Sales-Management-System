package com.mobilesales.ui;

import com.mobilesales.dao.LookupDAO;
import com.mobilesales.dao.SalesDAO;
import com.mobilesales.model.Sale;
import com.mobilesales.model.SaleItem;
import com.mobilesales.report.ReportService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class InvoicePanel extends JPanel {

    private JComboBox<LookupDAO.ComboItem> cmbCustomer;
    private JComboBox<LookupDAO.ComboItem> cmbProduct;
    private JTextField txtQty, txtDiscount;
    private JLabel lblTotal, lblNet;
    private JComboBox<String> cmbPay;
    private JTable tbl;
    private DefaultTableModel model;

    private final LookupDAO lookupDAO = new LookupDAO();
    private final SalesDAO salesDAO = new SalesDAO();
    private final ReportService reportService = new ReportService();

    private final List<SaleItem> cart = new ArrayList<>();

    public InvoicePanel() {
        setLayout(new BorderLayout(15, 15));
        setBackground(new Color(241, 245, 249));
        setBorder(new EmptyBorder(20, 20, 20, 20));

        add(createTop(), BorderLayout.NORTH);
        add(createCenter(), BorderLayout.CENTER);
        add(createBottom(), BorderLayout.SOUTH);

        loadCombos();

        txtDiscount.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { recalc(); }
            public void removeUpdate(DocumentEvent e) { recalc(); }
            public void changedUpdate(DocumentEvent e) { recalc(); }
        });

        txtQty.addActionListener(e -> addToCart());

        recalc();
    }

    public void refreshData() {
        loadCombos();
        recalc();
    }

    private JPanel createTop() {
        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);

        JLabel title = new JLabel("Sales Invoice");
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));

        top.add(title, BorderLayout.WEST);
        return top;
    }

    private JPanel createCenter() {
        JPanel center = new JPanel(new BorderLayout(15, 15));
        center.setOpaque(false);

        center.add(createFormCard(), BorderLayout.NORTH);
        center.add(createTableCard(), BorderLayout.CENTER);

        return center;
    }

    private JPanel createFormCard() {
        JPanel card = new JPanel(new GridLayout(2, 4, 12, 12));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(226, 232, 240)),
                new EmptyBorder(14, 14, 14, 14)
        ));

        cmbCustomer = new JComboBox<>();
        cmbProduct = new JComboBox<>();

        txtQty = new JTextField();
        txtDiscount = new JTextField("0");

        styleField(txtQty);
        styleField(txtDiscount);

        JButton btnAddToCart = createButton("Add to Cart", new Color(37, 99, 235));
        btnAddToCart.addActionListener(e -> addToCart());

        card.add(makeCol("Customer", cmbCustomer));
        card.add(makeCol("Product", cmbProduct));
        card.add(makeCol("Qty", txtQty));
        card.add(makeCol("Discount (LKR)", txtDiscount));
        card.add(new JLabel());
        card.add(new JLabel());
        card.add(new JLabel());
        card.add(btnAddToCart);

        return card;
    }

    private JPanel makeCol(String label, JComponent comp) {
        JPanel p = new JPanel(new BorderLayout(0, 6));
        p.setOpaque(false);

        JLabel l = new JLabel(label);
        l.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        l.setForeground(new Color(55, 65, 81));

        comp.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        p.add(l, BorderLayout.NORTH);
        p.add(comp, BorderLayout.CENTER);
        return p;
    }

    private JPanel createTableCard() {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createLineBorder(new Color(226, 232, 240)));

        model = new DefaultTableModel(new String[]{
                "Product ID", "Product", "Unit Price", "Qty", "Line Total"
        }, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };

        tbl = new JTable(model);
        tbl.setRowHeight(30);
        tbl.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tbl.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));

        JButton btnRemove = createButton("Remove Selected", new Color(220, 38, 38));
        btnRemove.addActionListener(e -> removeSelected());

        JPanel top = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        top.setBackground(Color.WHITE);
        top.add(btnRemove);

        card.add(top, BorderLayout.NORTH);
        card.add(new JScrollPane(tbl), BorderLayout.CENTER);

        return card;
    }

    private JPanel createBottom() {
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setOpaque(false);

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        left.setOpaque(false);

        cmbPay = new JComboBox<>(new String[]{"CASH", "CARD", "COD"});
        cmbPay.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        left.add(new JLabel("Payment:"));
        left.add(cmbPay);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        right.setOpaque(false);

        lblTotal = new JLabel("Total: 0.00");
        lblNet = new JLabel("Net: 0.00");
        lblTotal.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblNet.setFont(new Font("Segoe UI", Font.BOLD, 16));

        JButton btnSave = createButton("Save Invoice", new Color(16, 185, 129));
        btnSave.addActionListener(e -> saveInvoice(btnSave));

        right.add(lblTotal);
        right.add(lblNet);
        right.add(btnSave);

        bottom.add(left, BorderLayout.WEST);
        bottom.add(right, BorderLayout.EAST);

        return bottom;
    }

    private void styleField(JTextField f) {
        f.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(203, 213, 225)),
                new EmptyBorder(8, 10, 8, 10)
        ));
    }

    private JButton createButton(String text, Color bg) {
        JButton b = new JButton(text);
        b.setFont(new Font("Segoe UI", Font.BOLD, 14));
        b.setBackground(bg);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setBorder(new EmptyBorder(10, 14, 10, 14));
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.setOpaque(true);
        return b;
    }

    private void loadCombos() {
        try {
            cmbCustomer.removeAllItems();
            for (LookupDAO.ComboItem c : lookupDAO.getCustomers()) cmbCustomer.addItem(c);

            cmbProduct.removeAllItems();
            for (LookupDAO.ComboItem p : lookupDAO.getActiveProducts()) cmbProduct.addItem(p);

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Load Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void addToCart() {
        try {
            if (cmbCustomer.getSelectedItem() == null) throw new Exception("Add customers first.");
            if (cmbProduct.getSelectedItem() == null) throw new Exception("Add products first.");

            int qty;
            try { qty = Integer.parseInt(txtQty.getText().trim()); }
            catch (Exception ex) { throw new Exception("Qty must be an integer."); }
            if (qty <= 0) throw new Exception("Qty must be > 0.");

            LookupDAO.ComboItem prod = (LookupDAO.ComboItem) cmbProduct.getSelectedItem();

            int availableStock = extractStock(prod.text);
            if (availableStock != -1) {
                int alreadyInCart = 0;
                for (SaleItem it : cart) if (it.getProductId() == prod.id) alreadyInCart += it.getQty();
                if (alreadyInCart + qty > availableStock) {
                    throw new Exception("Not enough stock.\nAvailable: " + availableStock + "\nIn cart: " + alreadyInCart);
                }
            }

            double price = lookupDAO.getProductPrice(prod.id);

            String displayName = prod.text;
            if (displayName.contains("|")) displayName = displayName.split("\\|")[0].trim();

            String brand = displayName;
            String modelName = "";
            if (displayName.contains(" ")) {
                brand = displayName.split(" ")[0].trim();
                modelName = displayName.substring(brand.length()).trim();
            }

            for (SaleItem it : cart) {
                if (it.getProductId() == prod.id) {
                    it.setQty(it.getQty() + qty);
                    refreshCartTable();
                    recalc();
                    txtQty.setText("");
                    return;
                }
            }

            cart.add(new SaleItem(prod.id, brand, modelName, price, qty));
            refreshCartTable();
            recalc();
            txtQty.setText("");

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Validation", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void removeSelected() {
        int r = tbl.getSelectedRow();
        if (r == -1) return;
        cart.remove(r);
        refreshCartTable();
        recalc();
    }

    private void refreshCartTable() {
        model.setRowCount(0);
        for (SaleItem it : cart) {
            model.addRow(new Object[]{
                    it.getProductId(),
                    it.getBrand() + (it.getModel() == null || it.getModel().isBlank() ? "" : " " + it.getModel()),
                    it.getUnitPrice(),
                    it.getQty(),
                    it.getLineTotal()
            });
        }
    }

    private double parseDiscount(double total) throws Exception {
        String dTxt = txtDiscount.getText().trim();
        if (dTxt.isEmpty()) return 0;

        double discount;
        try { discount = Double.parseDouble(dTxt); }
        catch (Exception ex) { throw new Exception("Discount must be a number."); }

        if (discount < 0) discount = 0;
        if (discount > total) discount = total;

        txtDiscount.setText(String.valueOf(discount));
        return discount;
    }

    private void recalc() {
        double total = 0;
        for (SaleItem it : cart) total += it.getLineTotal();

        double discount = 0;
        try { discount = parseDiscount(total); }
        catch (Exception ignored) { discount = 0; }

        double net = total - discount;

        lblTotal.setText(String.format("Total: %.2f", total));
        lblNet.setText(String.format("Net: %.2f", net));
    }

    private void saveInvoice(JButton btnSave) {
        try {
            if (cmbCustomer.getSelectedItem() == null) throw new Exception("Select customer.");
            if (cart.isEmpty()) throw new Exception("Cart is empty.");

            btnSave.setEnabled(false);

            double total = 0;
            for (SaleItem it : cart) total += it.getLineTotal();

            double discount = parseDiscount(total);
            double net = total - discount;

            LookupDAO.ComboItem cust = (LookupDAO.ComboItem) cmbCustomer.getSelectedItem();

            Sale sale = new Sale();
            sale.setCustomerId(cust.id);
            sale.setPaymentType((String) cmbPay.getSelectedItem());
            sale.setTotalAmount(total);
            sale.setDiscount(discount);
            sale.setNetAmount(net);
            sale.setNote(null);
            sale.setItems(new ArrayList<>(cart));

            int saleId = salesDAO.saveSale(sale);

            int opt = JOptionPane.showConfirmDialog(
                    this,
                    "Invoice saved!\nInvoice ID: " + saleId + "\n\nPrint invoice now?",
                    "Saved",
                    JOptionPane.YES_NO_OPTION
            );

            if (opt == JOptionPane.YES_OPTION) {
                reportService.printInvoice(saleId);
            }

            cart.clear();
            refreshCartTable();
            txtDiscount.setText("0");
            txtQty.setText("");
            loadCombos();
            recalc();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Save Failed", JOptionPane.ERROR_MESSAGE);
        } finally {
            btnSave.setEnabled(true);
        }
    }

    private int extractStock(String text) {
        try {
            String lower = text.toLowerCase();
            int idx = lower.indexOf("stock");
            if (idx == -1) return -1;

            int colon = lower.indexOf(":", idx);
            if (colon == -1) return -1;

            String sub = text.substring(colon + 1).trim();
            if (sub.contains("|")) sub = sub.split("\\|")[0].trim();

            return Integer.parseInt(sub);
        } catch (Exception e) {
            return -1;
        }
    }
}