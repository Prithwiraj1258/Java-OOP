package com.srms.ui;

import com.srms.model.*;
import com.srms.service.RestaurantService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class ChefDashboard extends JFrame {
    private RestaurantService service;
    private Chef chefUser;

    private DefaultTableModel queueTableModel;
    private JTextArea txtOrderDetails;

    public ChefDashboard(RestaurantService service, Chef chefUser) {
        this.service = service;
        this.chefUser = chefUser;

        setTitle("SRMS - Chef Kitchen Display System (" + chefUser.getName() + ")");
        setSize(900, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        Color bgDark = new Color(30, 30, 46);

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(bgDark);
        setContentPane(mainPanel);

        // Header Bar
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(42, 42, 61));
        headerPanel.setBorder(new EmptyBorder(15, 20, 15, 20));

        JLabel lblTitle = new JLabel("CHEF KITCHEN DISPLAY SYSTEM - Real-Time Kitchen Queue");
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

        // Main Center Split Pane: Left (Queue Table), Right (Order Details text area)
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        splitPane.setDividerLocation(520);

        // Left Panel (Queue)
        JPanel leftPanel = new JPanel(new BorderLayout(10, 10));
        leftPanel.setBorder(new EmptyBorder(10, 10, 10, 10));

        queueTableModel = new DefaultTableModel(new String[]{"Order ID", "Table", "Status", "Placed Time"}, 0);
        JTable queueTable = new JTable(queueTableModel);
        queueTable.setRowHeight(25);
        leftPanel.add(new JScrollPane(queueTable), BorderLayout.CENTER);

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        JButton btnPreparing = new JButton("Start Preparing");
        btnPreparing.setBackground(new Color(241, 196, 15));
        btnPreparing.setFont(new Font("Segoe UI", Font.BOLD, 12));

        JButton btnServed = new JButton("Mark Served / Ready");
        btnServed.setBackground(new Color(46, 204, 113));
        btnServed.setForeground(Color.WHITE);
        btnServed.setFont(new Font("Segoe UI", Font.BOLD, 12));

        JButton btnRefresh = new JButton("Refresh Queue");

        actionPanel.add(btnPreparing);
        actionPanel.add(btnServed);
        actionPanel.add(btnRefresh);
        leftPanel.add(actionPanel, BorderLayout.SOUTH);

        // Right Panel (Order Ticket view)
        JPanel rightPanel = new JPanel(new BorderLayout(10, 10));
        rightPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        JLabel lblDetails = new JLabel("Order Details Ticket", SwingConstants.CENTER);
        lblDetails.setFont(new Font("Segoe UI", Font.BOLD, 14));
        rightPanel.add(lblDetails, BorderLayout.NORTH);

        txtOrderDetails = new JTextArea();
        txtOrderDetails.setFont(new Font("Monospaced", Font.PLAIN, 13));
        txtOrderDetails.setEditable(false);
        rightPanel.add(new JScrollPane(txtOrderDetails), BorderLayout.CENTER);

        splitPane.setLeftComponent(leftPanel);
        splitPane.setRightComponent(rightPanel);
        mainPanel.add(splitPane, BorderLayout.CENTER);

        queueTable.getSelectionModel().addListSelectionListener(e -> {
            int row = queueTable.getSelectedRow();
            if (row >= 0) {
                String orderId = (String) queueTableModel.getValueAt(row, 0);
                showOrderTicket(orderId);
            }
        });

        btnPreparing.addActionListener(e -> {
            int row = queueTable.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this, "Select an order from the kitchen queue first.");
                return;
            }
            String orderId = (String) queueTableModel.getValueAt(row, 0);
            service.updateOrderStatus(orderId, Order.OrderStatus.PREPARING);
            refreshQueue();
        });

        btnServed.addActionListener(e -> {
            int row = queueTable.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this, "Select an order from the kitchen queue first.");
                return;
            }
            String orderId = (String) queueTableModel.getValueAt(row, 0);
            service.updateOrderStatus(orderId, Order.OrderStatus.SERVED);
            refreshQueue();
            JOptionPane.showMessageDialog(this, "Order " + orderId + " marked as SERVED! Stock updated.");
        });

        btnRefresh.addActionListener(e -> refreshQueue());

        refreshQueue();
    }

    private void refreshQueue() {
        queueTableModel.setRowCount(0);
        txtOrderDetails.setText("");
        List<Order> queue = service.getKitchenQueue();
        for (Order o : queue) {
            queueTableModel.addRow(new Object[]{
                    o.getOrderId(),
                    o.getTableId(),
                    o.getStatus(),
                    o.getOrderTime().toLocalTime().toString().substring(0, 5)
            });
        }
    }

    private void showOrderTicket(String orderId) {
        for (Order o : service.getAllOrders()) {
            if (o.getOrderId().equalsIgnoreCase(orderId)) {
                StringBuilder sb = new StringBuilder();
                sb.append("===== KITCHEN ORDER TICKET =====\n");
                sb.append("Order ID: ").append(o.getOrderId()).append("\n");
                sb.append("Table: ").append(o.getTableId()).append("\n");
                sb.append("Time: ").append(o.getOrderTime().toLocalTime()).append("\n");
                sb.append("Status: ").append(o.getStatus()).append("\n");
                sb.append("--------------------------------\n");
                sb.append("ITEMS TO PREPARE:\n\n");
                for (OrderItem oi : o.getItems()) {
                    sb.append(String.format(" [ ] %-20s  x%d\n", oi.getMenuItem().getName(), oi.getQuantity()));
                    sb.append("     Category: ").append(oi.getMenuItem().getCategory()).append("\n\n");
                }
                sb.append("================================");
                txtOrderDetails.setText(sb.toString());
                break;
            }
        }
    }
}
