package com.mobilesales.ui;
import com.mobilesales.dao.AuthDAO;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class LoginForm extends JFrame {

    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JButton btnLogin;
    private JButton btnExit;

    public LoginForm() {
        setTitle("Mobile Sales System - Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // Fullscreen
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        setContentPane(root);

        // LEFT PANEL 
        JPanel left = new JPanel() {
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                GradientPaint gp = new GradientPaint(
                        0, 0, new Color(30, 41, 59),
                        0, getHeight(), new Color(15, 23, 42)
                );
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };

        left.setPreferredSize(new Dimension(450, 700));
        left.setLayout(new BorderLayout());
        left.setBorder(new EmptyBorder(80, 60, 60, 40));

        JPanel brandWrap = new JPanel();
        brandWrap.setOpaque(false);
        brandWrap.setLayout(new BoxLayout(brandWrap, BoxLayout.Y_AXIS));

        JLabel lblTitle = new JLabel("Mobile Sales");
        lblTitle.setForeground(Color.WHITE);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 48));

        JLabel lblTitle2 = new JLabel("Management System");
        lblTitle2.setForeground(new Color(148, 163, 184));
        lblTitle2.setFont(new Font("Segoe UI", Font.PLAIN, 22));

        JLabel lblDesc = new JLabel("Sales • Reports • Dashboard");
        lblDesc.setForeground(new Color(203, 213, 225));
        lblDesc.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        lblDesc.setBorder(new EmptyBorder(25, 0, 0, 0));

        brandWrap.add(lblTitle);
        brandWrap.add(Box.createVerticalStrut(15));
        brandWrap.add(lblTitle2);
        brandWrap.add(lblDesc);

        JLabel lblFooter = new JLabel("BK MOBILE ZONE");
        lblFooter.setForeground(new Color(100, 116, 139));
        lblFooter.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        left.add(brandWrap, BorderLayout.NORTH);
        left.add(lblFooter, BorderLayout.SOUTH);

        // RIGHT PANEL
        JPanel right = new JPanel(new GridBagLayout());
        right.setBackground(new Color(241, 245, 249));

        JPanel card = new JPanel();
        card.setPreferredSize(new Dimension(420, 450));
        card.setBackground(Color.WHITE);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(226, 232, 240), 1),
                new EmptyBorder(40, 40, 40, 40)
        ));

        JLabel lblSign = new JLabel("Sign in");
        lblSign.setFont(new Font("Segoe UI", Font.BOLD, 30));
        lblSign.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblHint = new JLabel("Use your staff account to continue.");
        lblHint.setForeground(new Color(107, 114, 128));
        lblHint.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblHint.setBorder(new EmptyBorder(10, 0, 25, 0));
        lblHint.setAlignmentX(Component.LEFT_ALIGNMENT);

        txtUsername = new JTextField();
        styleTextField(txtUsername);

        txtPassword = new JPasswordField();
        styleTextField(txtPassword);

        btnLogin = new JButton("Login");
        stylePrimaryButton(btnLogin);

        btnExit = new JButton("Exit");
        styleDangerButton(btnExit);

        btnLogin.addActionListener(e -> doLogin());
        btnExit.addActionListener(e -> System.exit(0));

        // Same size for fields & buttons
        Dimension fieldSize = new Dimension(Integer.MAX_VALUE, 45);
        txtUsername.setMaximumSize(fieldSize);
        txtPassword.setMaximumSize(fieldSize);
        btnLogin.setMaximumSize(fieldSize);
        btnExit.setMaximumSize(fieldSize);

        card.add(lblSign);
        card.add(lblHint);
        card.add(new JLabel("Username"));
        card.add(Box.createVerticalStrut(8));
        card.add(txtUsername);
        card.add(Box.createVerticalStrut(15));
        card.add(new JLabel("Password"));
        card.add(Box.createVerticalStrut(8));
        card.add(txtPassword);
        card.add(Box.createVerticalStrut(30));
        card.add(btnLogin);
        card.add(Box.createVerticalStrut(12));
        card.add(btnExit);

        right.add(card);

        root.add(left, BorderLayout.WEST);
        root.add(right, BorderLayout.CENTER);

        // Enter key login
        getRootPane().setDefaultButton(btnLogin);
        txtUsername.addActionListener(e -> doLogin());
        txtPassword.addActionListener(e -> doLogin());
    }

    private void doLogin() {
    String u = txtUsername.getText().trim();
    String p = new String(txtPassword.getPassword()).trim();

    if (u.isEmpty() || p.isEmpty()) {
        JOptionPane.showMessageDialog(this, "Please enter username and password.",
                "Validation", JOptionPane.WARNING_MESSAGE);
        return;
    }

    AuthDAO authDAO = new AuthDAO();
    boolean ok = authDAO.login(u, p);

    if (ok) {
        JOptionPane.showMessageDialog(this, "Login Success ");

        new MainFrame().setVisible(true);
        this.dispose();

    } else {
        JOptionPane.showMessageDialog(this, "Invalid username/password OR inactive account",
                "Login Failed", JOptionPane.ERROR_MESSAGE);
    }
}

    private void styleTextField(JTextField field) {
        field.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(203, 213, 225), 1),
                new EmptyBorder(10, 12, 10, 12)
        ));
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
    }

    private void stylePrimaryButton(JButton btn) {
        btn.setFont(new Font("Segoe UI", Font.BOLD, 15));
        btn.setForeground(Color.WHITE);
        btn.setBackground(new Color(37, 99, 235));
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setOpaque(true);
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
    }

    private void styleDangerButton(JButton btn) {
        btn.setFont(new Font("Segoe UI", Font.BOLD, 15));
        btn.setForeground(Color.WHITE);
        btn.setBackground(new Color(220, 38, 38)); // red
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setOpaque(true);
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LoginForm().setVisible(true));
    }
}