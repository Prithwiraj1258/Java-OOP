package com.srms.ui;

import com.srms.model.*;
import com.srms.service.RestaurantService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class LoginFrame extends JFrame {
    private RestaurantService service;

    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JComboBox<String> comboRole;

    public LoginFrame(RestaurantService service) {
        this.service = service;

        setTitle("Smart Restaurant Management System (SRMS) - Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(450, 520);
        setLocationRelativeTo(null);
        setResizable(false);

        // Styling
        Color bgDark = new Color(30, 30, 46);
        Color cardDark = new Color(42, 42, 61);
        Color accentPurple = new Color(108, 92, 231);
        Color textWhite = new Color(240, 240, 240);

        JPanel mainPanel = new JPanel();
        mainPanel.setBackground(bgDark);
        mainPanel.setLayout(new BorderLayout());
        mainPanel.setBorder(new EmptyBorder(30, 30, 30, 30));
        setContentPane(mainPanel);

        // Header
        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(bgDark);
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));

        JLabel lblTitle = new JLabel("SMART RESTAURANT");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblTitle.setForeground(accentPurple);
        lblTitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblSubtitle = new JLabel("Management System (SRMS)");
        lblSubtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblSubtitle.setForeground(new Color(180, 180, 200));
        lblSubtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        headerPanel.add(lblTitle);
        headerPanel.add(Box.createVerticalStrut(5));
        headerPanel.add(lblSubtitle);
        headerPanel.add(Box.createVerticalStrut(25));

        mainPanel.add(headerPanel, BorderLayout.NORTH);

        // Card Container
        JPanel cardPanel = new JPanel();
        cardPanel.setBackground(cardDark);
        cardPanel.setLayout(new GridLayout(6, 1, 10, 10));
        cardPanel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel lblRole = new JLabel("Select Login Role:");
        lblRole.setForeground(textWhite);
        lblRole.setFont(new Font("Segoe UI", Font.BOLD, 12));

        comboRole = new JComboBox<>(new String[]{"Admin", "Waiter", "Chef", "Cashier"});
        comboRole.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        JLabel lblUser = new JLabel("Username or User ID:");
        lblUser.setForeground(textWhite);
        lblUser.setFont(new Font("Segoe UI", Font.BOLD, 12));

        txtUsername = new JTextField("admin");
        txtUsername.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        JLabel lblPass = new JLabel("Password:");
        lblPass.setForeground(textWhite);
        lblPass.setFont(new Font("Segoe UI", Font.BOLD, 12));

        txtPassword = new JPasswordField("admin123");
        txtPassword.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        cardPanel.add(lblRole);
        cardPanel.add(comboRole);
        cardPanel.add(lblUser);
        cardPanel.add(txtUsername);
        cardPanel.add(lblPass);
        cardPanel.add(txtPassword);

        mainPanel.add(cardPanel, BorderLayout.CENTER);

        // Footer / Button Panel
        JPanel footerPanel = new JPanel(new BorderLayout());
        footerPanel.setBackground(bgDark);
        footerPanel.setBorder(new EmptyBorder(20, 0, 0, 0));

        JButton btnLogin = new JButton("LOGIN TO SYSTEM");
        btnLogin.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnLogin.setBackground(accentPurple);
        btnLogin.setForeground(Color.WHITE);
        btnLogin.setFocusPainted(false);
        btnLogin.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnLogin.setPreferredSize(new Dimension(0, 45));

        btnLogin.addActionListener(e -> performLogin());

        // Helper note
        JLabel lblHint = new JLabel("Demo Credentials: admin/admin123 | waiter123/pass123", SwingConstants.CENTER);
        lblHint.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        lblHint.setForeground(new Color(150, 150, 170));

        footerPanel.add(btnLogin, BorderLayout.NORTH);
        footerPanel.add(Box.createVerticalStrut(10), BorderLayout.CENTER);
        footerPanel.add(lblHint, BorderLayout.SOUTH);

        mainPanel.add(footerPanel, BorderLayout.SOUTH);

        comboRole.addActionListener(e -> updateDemoUserDefault());
    }

    private void updateDemoUserDefault() {
        String role = (String) comboRole.getSelectedItem();
        if ("Admin".equals(role)) {
            txtUsername.setText("admin");
            txtPassword.setText("admin123");
        } else if ("Waiter".equals(role)) {
            txtUsername.setText("U002");
            txtPassword.setText("pass123");
        } else if ("Chef".equals(role)) {
            txtUsername.setText("U003");
            txtPassword.setText("pass123");
        } else if ("Cashier".equals(role)) {
            txtUsername.setText("U004");
            txtPassword.setText("pass123");
        }
    }

    private void performLogin() {
        String inputUser = txtUsername.getText().trim();
        String inputPass = new String(txtPassword.getPassword());

        if (inputUser.isEmpty() || inputPass.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter both Username/ID and Password.", "Login Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        User user = service.login(inputUser, inputPass);
        if (user == null) {
            JOptionPane.showMessageDialog(this, "Invalid credentials. Please check your username/password.", "Authentication Failed", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String selectedRole = (String) comboRole.getSelectedItem();
        if (!user.getRole().equalsIgnoreCase(selectedRole)) {
            JOptionPane.showMessageDialog(this, "Account exists, but role mismatch! User is a " + user.getRole() + ", not " + selectedRole + ".", "Role Mismatch", JOptionPane.WARNING_MESSAGE);
            return;
        }

        user.showDashboard();
        this.dispose();

        // Launch role-specific dashboard
        SwingUtilities.invokeLater(() -> {
            if (user instanceof Admin) {
                new AdminDashboard(service, (Admin) user).setVisible(true);
            } else if (user instanceof Waiter) {
                new WaiterDashboard(service, (Waiter) user).setVisible(true);
            } else if (user instanceof Chef) {
                new ChefDashboard(service, (Chef) user).setVisible(true);
            } else if (user instanceof Cashier) {
                new CashierDashboard(service, (Cashier) user).setVisible(true);
            }
        });
    }
}
