package com.mobilesales.ui;

import com.mobilesales.dao.ProductDAO;
import com.mobilesales.model.Product;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class ProductPanel extends JPanel {

    private JTextField txtId, txtBrand, txtModel, txtPrice, txtStock, txtSearch;
    private JComboBox<String> cmbStatus;
    private JTable table;
    private DefaultTableModel model;

    private final ProductDAO dao = new ProductDAO();

    public ProductPanel() {
        setLayout(new BorderLayout(15, 15));
        setBackground(new Color(241, 245, 249));
        setBorder(new EmptyBorder(20, 20, 20, 20));

        add(createTopBar(), BorderLayout.NORTH);
        add(createCenter(), BorderLayout.CENTER);

        loadAll();
    }

    private JPanel createTopBar() {
        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);

        JLabel title = new JLabel("Products Management");
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));

        txtSearch = new JTextField(20);
        styleField(txtSearch);

        JButton btnSearch = createButtonSmall("Search", new Color(37, 99, 235));
        JButton btnLoadAll = createButtonSmall("Load All", new Color(100, 116, 139));

        btnSearch.addActionListener(e -> search());
        btnLoadAll.addActionListener(e -> loadAll());

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        right.setOpaque(false);
        right.add(txtSearch);
        right.add(btnSearch);
        right.add(btnLoadAll);

        top.add(title, BorderLayout.WEST);
        top.add(right, BorderLayout.EAST);

        return top;
    }

    private JPanel createCenter() {
        JPanel center = new JPanel(new BorderLayout(15, 15));
        center.setOpaque(false);

        center.add(createFormCard(), BorderLayout.WEST);
        center.add(createTableCard(), BorderLayout.CENTER);

        return center;
    }

    private JPanel createFormCard() {

        JPanel card = new JPanel();
        card.setPreferredSize(new Dimension(400, 600));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(226, 232, 240)),
                new EmptyBorder(20, 20, 20, 20)
        ));
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        JLabel lbl = new JLabel("Product Details");
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        txtId = new JTextField();
        txtId.setEnabled(false);
        styleField(txtId);

        txtBrand = new JTextField();
        styleField(txtBrand);

        txtModel = new JTextField();
        styleField(txtModel);

        txtPrice = new JTextField();
        styleField(txtPrice);

        txtStock = new JTextField();
        styleField(txtStock);

        cmbStatus = new JComboBox<>(new String[]{"ACTIVE", "INACTIVE"});
        cmbStatus.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
        cmbStatus.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton btnAdd = createButton("Add", new Color(16, 185, 129));
        JButton btnUpdate = createButton("Update", new Color(245, 158, 11));
        JButton btnDelete = createButton("Delete", new Color(220, 38, 38));
        JButton btnClear = createButton("Clear", new Color(100, 116, 139));

        btnAdd.addActionListener(e -> addProduct());
        btnUpdate.addActionListener(e -> updateProduct());
        btnDelete.addActionListener(e -> deleteProduct());
        btnClear.addActionListener(e -> clearForm());

        card.add(lbl);
        card.add(Box.createVerticalStrut(15));

        card.add(makeLabel("ID"));
        card.add(txtId);

        card.add(Box.createVerticalStrut(12));
        card.add(makeLabel("Brand"));
        card.add(txtBrand);

        card.add(Box.createVerticalStrut(12));
        card.add(makeLabel("Model"));
        card.add(txtModel);

        card.add(Box.createVerticalStrut(12));
        card.add(makeLabel("Price (LKR)"));
        card.add(txtPrice);

        card.add(Box.createVerticalStrut(12));
        card.add(makeLabel("Stock Qty"));
        card.add(txtStock);

        card.add(Box.createVerticalStrut(12));
        card.add(makeLabel("Status"));
        card.add(cmbStatus);

        card.add(Box.createVerticalStrut(25));
        card.add(btnAdd);
        card.add(Box.createVerticalStrut(10));
        card.add(btnUpdate);
        card.add(Box.createVerticalStrut(10));
        card.add(btnDelete);
        card.add(Box.createVerticalStrut(10));
        card.add(btnClear);

        return card;
    }

    private JPanel createTableCard() {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createLineBorder(new Color(226, 232, 240)));

        model = new DefaultTableModel(
                new String[]{"ID", "Brand", "Model", "Price", "Stock", "Status"}, 0
        ) {
            public boolean isCellEditable(int r, int c) { return false; }
        };

        table = new JTable(model);
        table.setRowHeight(30);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        table.getTableHeader().setBackground(new Color(241,245,249));

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() != -1) {
                fillFormFromTable();
            }
        });

        card.add(new JScrollPane(table), BorderLayout.CENTER);
        return card;
    }

    private JLabel makeLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    private void styleField(JTextField f) {
        f.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
        f.setAlignmentX(Component.LEFT_ALIGNMENT);
        f.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(203, 213, 225)),
                new EmptyBorder(10, 12, 10, 12)
        ));
    }

    
    private JButton createButton(String text, Color bg) {
        JButton b = new JButton(text);
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
        b.setAlignmentX(Component.LEFT_ALIGNMENT);
        b.setFont(new Font("Segoe UI", Font.BOLD, 14));
        b.setBackground(bg);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setBorder(new EmptyBorder(12, 12, 12, 12));
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.setOpaque(true);
        return b;
    }

    
    private JButton createButtonSmall(String text, Color bg) {
        JButton b = new JButton(text);
        b.setFont(new Font("Segoe UI", Font.BOLD, 13));
        b.setBackground(bg);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setBorder(new EmptyBorder(10, 12, 10, 12));
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.setOpaque(true);
        return b;
    }

    private void loadAll() {
        try {
            refreshTable(dao.getAllProducts());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "DB Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void search() {
        try {
            refreshTable(dao.searchProducts(txtSearch.getText().trim()));
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "DB Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void refreshTable(List<Product> list) {
        model.setRowCount(0);
        for (Product p : list) {
            model.addRow(new Object[]{
                    p.getProductId(), p.getBrand(), p.getModel(),
                    p.getPrice(), p.getStockQty(), p.getStatus()
            });
        }
    }

    private void fillFormFromTable() {
        int r = table.getSelectedRow();
        txtId.setText(model.getValueAt(r, 0).toString());
        txtBrand.setText(model.getValueAt(r, 1).toString());
        txtModel.setText(model.getValueAt(r, 2).toString());
        txtPrice.setText(model.getValueAt(r, 3).toString());
        txtStock.setText(model.getValueAt(r, 4).toString());
        cmbStatus.setSelectedItem(model.getValueAt(r, 5).toString());
    }

    private void clearForm() {
        txtId.setText("");
        txtBrand.setText("");
        txtModel.setText("");
        txtPrice.setText("");
        txtStock.setText("");
        cmbStatus.setSelectedIndex(0);
        table.clearSelection();
    }

    // =========================
    // CRUD LOGIC
    // =========================
    private Product readForm(boolean needId) {
        if (needId && txtId.getText().trim().isEmpty())
            throw new IllegalArgumentException("Select a product from the table first.");

        String brand = txtBrand.getText().trim();
        String modelName = txtModel.getText().trim();
        String priceTxt = txtPrice.getText().trim();
        String stockTxt = txtStock.getText().trim();
        String status = cmbStatus.getSelectedItem().toString();

        if (brand.isEmpty() || modelName.isEmpty() || priceTxt.isEmpty() || stockTxt.isEmpty())
            throw new IllegalArgumentException("All fields are required.");

        double price;
        int stock;

        try { price = Double.parseDouble(priceTxt); }
        catch (NumberFormatException e) { throw new IllegalArgumentException("Price must be a number."); }

        try { stock = Integer.parseInt(stockTxt); }
        catch (NumberFormatException e) { throw new IllegalArgumentException("Stock Qty must be an integer."); }

        if (price <= 0) throw new IllegalArgumentException("Price must be > 0.");
        if (stock < 0) throw new IllegalArgumentException("Stock cannot be negative.");

        Product p = new Product();
        if (needId) p.setProductId(Integer.parseInt(txtId.getText().trim()));
        p.setBrand(brand);
        p.setModel(modelName);
        p.setPrice(price);
        p.setStockQty(stock);
        p.setStatus(status);

        return p;
    }

    private void addProduct() {
        try {
            Product p = readForm(false);
            if (dao.addProduct(p)) {
                JOptionPane.showMessageDialog(this, "Product Added ✅");
                clearForm();
                loadAll();
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateProduct() {
        try {
            Product p = readForm(true);
            if (dao.updateProduct(p)) {
                JOptionPane.showMessageDialog(this, "Product Updated ✅");
                clearForm();
                loadAll();
            } else {
                JOptionPane.showMessageDialog(this, "Update failed (No rows updated).", "Warning", JOptionPane.WARNING_MESSAGE);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteProduct() {
        try {
            if (txtId.getText().trim().isEmpty())
                throw new IllegalArgumentException("Select a product from the table first.");

            int id = Integer.parseInt(txtId.getText().trim());

            int ans = JOptionPane.showConfirmDialog(this, "Delete this product?", "Confirm",
                    JOptionPane.YES_NO_OPTION);

            if (ans != JOptionPane.YES_OPTION) return;

            if (dao.deleteProduct(id)) {
                JOptionPane.showMessageDialog(this, "Product Deleted ✅");
                clearForm();
                loadAll();
            } else {
                JOptionPane.showMessageDialog(this, "Delete failed (No rows deleted).", "Warning", JOptionPane.WARNING_MESSAGE);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}