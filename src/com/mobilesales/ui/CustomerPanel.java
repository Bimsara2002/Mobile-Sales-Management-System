package com.mobilesales.ui;

import com.mobilesales.dao.CustomerDAO;
import com.mobilesales.model.Customer;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class CustomerPanel extends JPanel {

    private JTextField txtId, txtName, txtPhone, txtEmail, txtSearch;
    private JTextArea txtAddress;
    private JTable table;
    private DefaultTableModel model;

    private final CustomerDAO dao = new CustomerDAO();

    public CustomerPanel() {
        setLayout(new BorderLayout(15, 15));
        setBackground(new Color(241, 245, 249));
        setBorder(new EmptyBorder(20, 20, 20, 20));

        add(createTopBar(), BorderLayout.NORTH);
        add(createCenter(), BorderLayout.CENTER);

        loadAll();
    }

    private JPanel createTopBar() {
        JPanel top = new JPanel(new BorderLayout(10, 10));
        top.setOpaque(false);

        JLabel title = new JLabel("Customers Management");
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        searchPanel.setOpaque(false);

        txtSearch = new JTextField(22);
        styleField(txtSearch);

        JButton btnSearch = createButton("Search", new Color(37, 99, 235));
        JButton btnLoadAll = createButton("Load All", new Color(100, 116, 139));

        btnSearch.addActionListener(e -> search());
        btnLoadAll.addActionListener(e -> loadAll());

        searchPanel.add(txtSearch);
        searchPanel.add(btnSearch);
        searchPanel.add(btnLoadAll);

        top.add(title, BorderLayout.WEST);
        top.add(searchPanel, BorderLayout.EAST);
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
        card.setPreferredSize(new Dimension(380, 520));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(226, 232, 240)),
                new EmptyBorder(16, 16, 16, 16)
        ));
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        JLabel lbl = new JLabel("Customer Details");
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        txtId = new JTextField();
        txtId.setEnabled(false);
        styleField(txtId);

        txtName = new JTextField();
        styleField(txtName);

        txtPhone = new JTextField();
        styleField(txtPhone);

        txtEmail = new JTextField();
        styleField(txtEmail);

        txtAddress = new JTextArea(4, 20);
        txtAddress.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtAddress.setLineWrap(true);
        txtAddress.setWrapStyleWord(true);
        JScrollPane addrScroll = new JScrollPane(txtAddress);
        addrScroll.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton btnAdd = createButton("Add", new Color(16, 185, 129));
        JButton btnUpdate = createButton("Update", new Color(245, 158, 11));
        JButton btnDelete = createButton("Delete", new Color(220, 38, 38));
        JButton btnClear = createButton("Clear", new Color(100, 116, 139));

        btnAdd.addActionListener(e -> addCustomer());
        btnUpdate.addActionListener(e -> updateCustomer());
        btnDelete.addActionListener(e -> deleteCustomer());
        btnClear.addActionListener(e -> clearForm());

        card.add(lbl);
        card.add(Box.createVerticalStrut(12));
        card.add(makeLabel("ID"));
        card.add(txtId);
        card.add(Box.createVerticalStrut(10));
        card.add(makeLabel("Name"));
        card.add(txtName);
        card.add(Box.createVerticalStrut(10));
        card.add(makeLabel("Phone"));
        card.add(txtPhone);
        card.add(Box.createVerticalStrut(10));
        card.add(makeLabel("Email"));
        card.add(txtEmail);
        card.add(Box.createVerticalStrut(10));
        card.add(makeLabel("Address"));
        card.add(Box.createVerticalStrut(6));
        card.add(addrScroll);
        card.add(Box.createVerticalStrut(16));
        card.add(btnAdd);
        card.add(Box.createVerticalStrut(8));
        card.add(btnUpdate);
        card.add(Box.createVerticalStrut(8));
        card.add(btnDelete);
        card.add(Box.createVerticalStrut(8));
        card.add(btnClear);

        return card;
    }

    private JPanel createTableCard() {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createLineBorder(new Color(226, 232, 240)));

        model = new DefaultTableModel(new String[]{
                "ID", "Name", "Phone", "Email", "Address"
        }, 0) {
            public boolean isCellEditable(int row, int col) { return false; }
        };

        table = new JTable(model);
        table.setRowHeight(30);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        table.getTableHeader().setBackground(new Color(241, 245, 249));

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() != -1) fillFormFromTable();
        });

        card.add(new JScrollPane(table), BorderLayout.CENTER);
        return card;
    }

    private JLabel makeLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        l.setForeground(new Color(55, 65, 81));
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        l.setBorder(new EmptyBorder(0, 0, 4, 0));
        return l;
    }

    private void styleField(JTextField f) {
        f.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        f.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(203, 213, 225)),
                new EmptyBorder(8, 10, 8, 10)
        ));
        f.setAlignmentX(Component.LEFT_ALIGNMENT);
    }

    private JButton createButton(String text, Color bg) {
        JButton b = new JButton(text);
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        b.setFont(new Font("Segoe UI", Font.BOLD, 14));
        b.setBackground(bg);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setBorder(new EmptyBorder(10, 12, 10, 12));
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.setOpaque(true);
        b.setAlignmentX(Component.LEFT_ALIGNMENT);
        return b;
    }

    private void loadAll() {
        try {
            refreshTable(dao.all());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "DB Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void search() {
        try {
            refreshTable(dao.search(txtSearch.getText().trim()));
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "DB Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void refreshTable(List<Customer> list) {
        model.setRowCount(0);
        for (Customer c : list) {
            model.addRow(new Object[]{c.getCustomerId(), c.getName(), c.getPhone(), c.getEmail(), c.getAddress()});
        }
    }

    private void fillFormFromTable() {
        int r = table.getSelectedRow();
        txtId.setText(model.getValueAt(r, 0).toString());
        txtName.setText(model.getValueAt(r, 1).toString());
        txtPhone.setText(model.getValueAt(r, 2).toString());
        txtEmail.setText(model.getValueAt(r, 3).toString());
        txtAddress.setText(model.getValueAt(r, 4).toString());
    }

    private void clearForm() {
        txtId.setText("");
        txtName.setText("");
        txtPhone.setText("");
        txtEmail.setText("");
        txtAddress.setText("");
        table.clearSelection();
    }

    private Customer readForm(boolean needId) {
        if (needId && txtId.getText().trim().isEmpty())
            throw new IllegalArgumentException("Select a customer from table first.");

        String name = txtName.getText().trim();
        String phone = txtPhone.getText().trim();
        String email = txtEmail.getText().trim();
        String address = txtAddress.getText().trim();

        if (name.isEmpty() || phone.isEmpty())
            throw new IllegalArgumentException("Name and Phone are required.");

        if (!phone.matches("\\d{10}"))
            throw new IllegalArgumentException("Phone must be 10 digits. (ex: 0771234567)");

        if (!email.isEmpty() && !email.contains("@"))
            throw new IllegalArgumentException("Email is invalid.");

        Customer c = new Customer();
        if (needId) c.setCustomerId(Integer.parseInt(txtId.getText().trim()));
        c.setName(name);
        c.setPhone(phone);
        c.setEmail(email);
        c.setAddress(address);
        return c;
    }

    private void addCustomer() {
        try {
            boolean ok = dao.add(readForm(false));
            if (ok) {
                JOptionPane.showMessageDialog(this, "Customer added ");
                clearForm();
                loadAll();
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateCustomer() {
        try {
            boolean ok = dao.update(readForm(true));
            if (ok) {
                JOptionPane.showMessageDialog(this, "Customer updated ");
                clearForm();
                loadAll();
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteCustomer() {
        try {
            if (txtId.getText().trim().isEmpty())
                throw new IllegalArgumentException("Select a customer first.");

            int id = Integer.parseInt(txtId.getText().trim());

            int ans = JOptionPane.showConfirmDialog(this, "Delete this customer?", "Confirm",
                    JOptionPane.YES_NO_OPTION);
            if (ans != JOptionPane.YES_OPTION) return;

            boolean ok = dao.delete(id);
            if (ok) {
                JOptionPane.showMessageDialog(this, "Customer deleted ");
                clearForm();
                loadAll();
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
