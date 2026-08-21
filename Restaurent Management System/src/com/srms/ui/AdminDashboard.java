package com.srms.ui;

import com.srms.exception.DuplicateRecordException;
import com.srms.model.*;
import com.srms.model.MenuItem;
import com.srms.service.RestaurantService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.io.File;
import java.util.Map;

public class AdminDashboard extends JFrame {
    private RestaurantService service;
    private Admin adminUser;

    private JTabbedPane tabbedPane;
    private DefaultTableModel menuTableModel;
    private DefaultTableModel staffTableModel;
    private DefaultTableModel inventoryTableModel;
    private JTextArea txtReportArea;

    public AdminDashboard(RestaurantService service, Admin adminUser) {
        this.service = service;
        this.adminUser = adminUser;

        setTitle("SRMS - Admin Dashboard (" + adminUser.getName() + ")");
        setSize(950, 680);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        Color bgDark = new Color(30, 30, 46);
        Color accentPurple = new Color(108, 92, 231);

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(bgDark);
        setContentPane(mainPanel);

        // Header Bar
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(42, 42, 61));
        headerPanel.setBorder(new EmptyBorder(15, 20, 15, 20));

        JLabel lblTitle = new JLabel("ADMIN DASHBOARD - Smart Restaurant Management System");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblTitle.setForeground(Color.WHITE);

        JButton btnLogout = new JButton("LOGOUT");
        btnLogout.setBackground(new Color(235, 77, 75));
        btnLogout.setForeground(Color.WHITE);
        btnLogout.setFocusPainted(false);
        btnLogout.addActionListener(e -> {
            service.logout();
            dispose();
            new LoginFrame(service).setVisible(true);
        });

        headerPanel.add(lblTitle, BorderLayout.WEST);
        headerPanel.add(btnLogout, BorderLayout.EAST);
        mainPanel.add(headerPanel, BorderLayout.NORTH);

        // Tabs
        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Segoe UI", Font.BOLD, 13));

        tabbedPane.addTab("Menu Management", createMenuTab());
        tabbedPane.addTab("Staff Management", createStaffTab());
        tabbedPane.addTab("Inventory Monitor", createInventoryTab());
        tabbedPane.addTab("Sales & Inventory Reports", createReportsTab());

        mainPanel.add(tabbedPane, BorderLayout.CENTER);

        refreshAllTables();
    }

    private JPanel createMenuTab() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));

        menuTableModel = new DefaultTableModel(new String[]{"ID", "Name", "Category", "Price ($)", "Available"}, 0);
        JTable table = new JTable(menuTableModel);
        table.setRowHeight(25);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        JButton btnAdd = new JButton("Add Menu Item");
        JButton btnUpdatePrice = new JButton("Update Price");
        JButton btnToggleAvail = new JButton("Toggle Availability");
        JButton btnDelete = new JButton("Delete Item");

        actionPanel.add(btnAdd);
        actionPanel.add(btnUpdatePrice);
        actionPanel.add(btnToggleAvail);
        actionPanel.add(btnDelete);
        panel.add(actionPanel, BorderLayout.SOUTH);

        btnAdd.addActionListener(e -> {
            JTextField txtId = new JTextField();
            JTextField txtName = new JTextField();
            JComboBox<String> comboCat = new JComboBox<>(new String[]{"Appetizer", "Main Course", "Beverage", "Dessert"});
            JTextField txtPrice = new JTextField();

            Object[] message = {
                    "Item ID:", txtId,
                    "Item Name:", txtName,
                    "Category:", comboCat,
                    "Price ($):", txtPrice
            };

            int option = JOptionPane.showConfirmDialog(this, message, "Add New Menu Item", JOptionPane.OK_CANCEL_OPTION);
            if (option == JOptionPane.OK_OPTION) {
                try {
                    String id = txtId.getText().trim();
                    String name = txtName.getText().trim();
                    String cat = (String) comboCat.getSelectedItem();
                    double price = Double.parseDouble(txtPrice.getText().trim());

                    if (id.isEmpty() || name.isEmpty()) {
                        throw new IllegalArgumentException("ID and Name cannot be empty.");
                    }

                    service.addMenuItem(new MenuItem(id, name, cat, price));
                    refreshMenuTable();
                    JOptionPane.showMessageDialog(this, "Menu item added successfully!");
                } catch (DuplicateRecordException ex) {
                    JOptionPane.showMessageDialog(this, ex.getMessage(), "Duplicate ID", JOptionPane.ERROR_MESSAGE);
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "Invalid input: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        btnUpdatePrice.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this, "Select a menu item first.");
                return;
            }
            String id = (String) menuTableModel.getValueAt(row, 0);
            String input = JOptionPane.showInputDialog(this, "Enter new price for item " + id + ":");
            if (input != null && !input.trim().isEmpty()) {
                try {
                    double price = Double.parseDouble(input.trim());
                    service.updateMenuItemPrice(id, price);
                    refreshMenuTable();
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "Invalid price value.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        btnToggleAvail.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this, "Select a menu item first.");
                return;
            }
            String id = (String) menuTableModel.getValueAt(row, 0);
            boolean current = menuTableModel.getValueAt(row, 4).equals("Yes");
            service.setMenuItemAvailability(id, !current);
            refreshMenuTable();
        });

        btnDelete.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this, "Select a menu item first.");
                return;
            }
            String id = (String) menuTableModel.getValueAt(row, 0);
            int confirm = JOptionPane.showConfirmDialog(this, "Delete item " + id + "?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                service.removeMenuItem(id);
                refreshMenuTable();
            }
        });

        return panel;
    }

    private JPanel createStaffTab() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));

        staffTableModel = new DefaultTableModel(new String[]{"User ID", "Name", "Role", "Email", "Employee ID"}, 0);
        JTable table = new JTable(staffTableModel);
        table.setRowHeight(25);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        JButton btnAddStaff = new JButton("Add Staff Member");
        JButton btnRemoveStaff = new JButton("Remove Staff");

        actionPanel.add(btnAddStaff);
        actionPanel.add(btnRemoveStaff);
        panel.add(actionPanel, BorderLayout.SOUTH);

        btnAddStaff.addActionListener(e -> {
            JTextField txtId = new JTextField();
            JTextField txtName = new JTextField();
            JComboBox<String> comboRole = new JComboBox<>(new String[]{"Admin", "Waiter", "Chef", "Cashier"});
            JTextField txtEmail = new JTextField();
            JPasswordField txtPass = new JPasswordField();
            JTextField txtEmpId = new JTextField();

            Object[] message = {
                    "User ID:", txtId,
                    "Full Name:", txtName,
                    "Role:", comboRole,
                    "Email:", txtEmail,
                    "Password:", txtPass,
                    "Employee ID:", txtEmpId
            };

            int option = JOptionPane.showConfirmDialog(this, message, "Register New Staff Member", JOptionPane.OK_CANCEL_OPTION);
            if (option == JOptionPane.OK_OPTION) {
                try {
                    String id = txtId.getText().trim();
                    String name = txtName.getText().trim();
                    String role = (String) comboRole.getSelectedItem();
                    String email = txtEmail.getText().trim();
                    String pass = new String(txtPass.getPassword()).trim();
                    String empId = txtEmpId.getText().trim();

                    if (id.isEmpty() || name.isEmpty() || pass.isEmpty()) {
                        throw new IllegalArgumentException("User ID, Name, and Password are required.");
                    }

                    User newUser = null;
                    if ("Admin".equals(role)) {
                        newUser = new Admin(id, name, email, pass, empId);
                    } else if ("Waiter".equals(role)) {
                        newUser = new Waiter(id, name, email, pass, empId);
                    } else if ("Chef".equals(role)) {
                        newUser = new Chef(id, name, email, pass, empId);
                    } else if ("Cashier".equals(role)) {
                        newUser = new Cashier(id, name, email, pass, empId);
                    }

                    service.addUser(newUser);
                    refreshStaffTable();
                    JOptionPane.showMessageDialog(this, "Staff member added successfully!");
                } catch (DuplicateRecordException ex) {
                    JOptionPane.showMessageDialog(this, ex.getMessage(), "Duplicate ID", JOptionPane.ERROR_MESSAGE);
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "Error adding staff: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        btnRemoveStaff.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this, "Select a staff member first.");
                return;
            }
            String id = (String) staffTableModel.getValueAt(row, 0);
            if (id.equalsIgnoreCase(adminUser.getUserId())) {
                JOptionPane.showMessageDialog(this, "You cannot delete your own active Admin account!", "Operation Denied", JOptionPane.WARNING_MESSAGE);
                return;
            }
            int confirm = JOptionPane.showConfirmDialog(this, "Remove staff member " + id + "?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                service.removeUser(id);
                refreshStaffTable();
            }
        });

        return panel;
    }

    private JPanel createInventoryTab() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));

        inventoryTableModel = new DefaultTableModel(new String[]{"Item ID", "Name", "Stock Quantity", "Unit", "Reorder Level", "Low Stock Alert"}, 0);
        JTable table = new JTable(inventoryTableModel);
        table.setRowHeight(25);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        JButton btnAddInv = new JButton("Add Inventory Item");
        JButton btnUpdateStock = new JButton("Update Stock Level");

        actionPanel.add(btnAddInv);
        actionPanel.add(btnUpdateStock);
        panel.add(actionPanel, BorderLayout.SOUTH);

        btnAddInv.addActionListener(e -> {
            JTextField txtId = new JTextField();
            JTextField txtName = new JTextField();
            JTextField txtQty = new JTextField();
            JTextField txtUnit = new JTextField("kg");
            JTextField txtReorder = new JTextField("10");

            Object[] message = {
                    "Item ID:", txtId,
                    "Item Name:", txtName,
                    "Initial Quantity:", txtQty,
                    "Unit (kg, pcs, liters):", txtUnit,
                    "Reorder Level:", txtReorder
            };

            int option = JOptionPane.showConfirmDialog(this, message, "Add Inventory Stock Item", JOptionPane.OK_CANCEL_OPTION);
            if (option == JOptionPane.OK_OPTION) {
                try {
                    String id = txtId.getText().trim();
                    String name = txtName.getText().trim();
                    double qty = Double.parseDouble(txtQty.getText().trim());
                    String unit = txtUnit.getText().trim();
                    double reorder = Double.parseDouble(txtReorder.getText().trim());

                    service.addOrUpdateInventoryItem(new InventoryItem(id, name, qty, unit, reorder));
                    refreshInventoryTable();
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "Invalid input: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        btnUpdateStock.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this, "Select an inventory item first.");
                return;
            }
            String id = (String) inventoryTableModel.getValueAt(row, 0);
            String input = JOptionPane.showInputDialog(this, "Enter quantity adjustment (+ to add stock, - to deduct stock):");
            if (input != null && !input.trim().isEmpty()) {
                try {
                    double delta = Double.parseDouble(input.trim());
                    service.updateStock(id, delta);
                    refreshInventoryTable();
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "Invalid quantity adjustment: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        return panel;
    }

    private JPanel createReportsTab() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));

        txtReportArea = new JTextArea();
        txtReportArea.setFont(new Font("Monospaced", Font.PLAIN, 13));
        txtReportArea.setEditable(false);
        panel.add(new JScrollPane(txtReportArea), BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        JButton btnGenSales = new JButton("Generate Daily Sales Report");
        JButton btnGenInv = new JButton("Generate Inventory Report");
        JButton btnExport = new JButton("Export Report to Text File");

        btnPanel.add(btnGenSales);
        btnPanel.add(btnGenInv);
        btnPanel.add(btnExport);
        panel.add(btnPanel, BorderLayout.SOUTH);

        btnGenSales.addActionListener(e -> {
            txtReportArea.setText(service.generateSalesReport());
        });

        btnGenInv.addActionListener(e -> {
            txtReportArea.setText(service.generateInventoryReport());
        });

        btnExport.addActionListener(e -> {
            String content = txtReportArea.getText();
            if (content.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Generate a report first before exporting.");
                return;
            }
            JFileChooser chooser = new JFileChooser();
            chooser.setSelectedFile(new File("SRMS_Report.txt"));
            int result = chooser.showSaveDialog(this);
            if (result == JFileChooser.APPROVE_OPTION) {
                File file = chooser.getSelectedFile();
                try (java.io.PrintWriter pw = new java.io.PrintWriter(file)) {
                    pw.println(content);
                    JOptionPane.showMessageDialog(this, "Report exported successfully to: " + file.getAbsolutePath());
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "Export error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        return panel;
    }

    private void refreshAllTables() {
        refreshMenuTable();
        refreshStaffTable();
        refreshInventoryTable();
    }

    private void refreshMenuTable() {
        menuTableModel.setRowCount(0);
        for (MenuItem m : service.getMenuItems()) {
            menuTableModel.addRow(new Object[]{
                    m.getItemId(),
                    m.getName(),
                    m.getCategory(),
                    String.format("%.2f", m.getPrice()),
                    m.isAvailable() ? "Yes" : "No"
            });
        }
    }

    private void refreshStaffTable() {
        staffTableModel.setRowCount(0);
        for (User u : service.getAllUsers()) {
            String empId = "";
            if (u instanceof Admin) empId = ((Admin) u).getEmployeeId();
            else if (u instanceof Waiter) empId = ((Waiter) u).getEmployeeId();
            else if (u instanceof Chef) empId = ((Chef) u).getEmployeeId();
            else if (u instanceof Cashier) empId = ((Cashier) u).getEmployeeId();

            staffTableModel.addRow(new Object[]{
                    u.getUserId(),
                    u.getName(),
                    u.getRole(),
                    u.getEmail(),
                    empId
            });
        }
    }

    private void refreshInventoryTable() {
        inventoryTableModel.setRowCount(0);
        Map<String, InventoryItem> invMap = service.getInventoryMap();
        for (InventoryItem inv : invMap.values()) {
            inventoryTableModel.addRow(new Object[]{
                    inv.getItemId(),
                    inv.getName(),
                    inv.getQuantity(),
                    inv.getUnit(),
                    inv.getReorderLevel(),
                    inv.checkReorderStatus() ? "YES - LOW STOCK!" : "OK"
            });
        }
    }
}
