package com.srms.ui;

import com.srms.exception.ItemNotAvailableException;
import com.srms.exception.TableNotAvailableException;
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
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class WaiterDashboard extends JFrame {
    private RestaurantService service;
    private Waiter waiterUser;

    private JPanel tablesPanel;
    private DefaultTableModel ordersTableModel;

    public WaiterDashboard(RestaurantService service, Waiter waiterUser) {
        this.service = service;
        this.waiterUser = waiterUser;

        setTitle("SRMS - Waiter Dashboard (" + waiterUser.getName() + ")");
        setSize(950, 680);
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

        JLabel lblTitle = new JLabel("WAITER DASHBOARD - Table & Order Management");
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

        // Main split pane: Left (Dining Floor Tables), Right (Active Orders Table)
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        splitPane.setDividerLocation(480);

        // Left Panel (Dining Floor Grid)
        JPanel leftPanel = new JPanel(new BorderLayout());
        leftPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        JLabel lblFloor = new JLabel("Dining Floor Table Layout", SwingConstants.CENTER);
        lblFloor.setFont(new Font("Segoe UI", Font.BOLD, 14));
        leftPanel.add(lblFloor, BorderLayout.NORTH);

        tablesPanel = new JPanel(new GridLayout(0, 2, 12, 12));
        JScrollPane tablesScroll = new JScrollPane(tablesPanel);
        leftPanel.add(tablesScroll, BorderLayout.CENTER);

        // Right Panel (Active Orders)
        JPanel rightPanel = new JPanel(new BorderLayout());
        rightPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        JLabel lblOrders = new JLabel("Live Active Orders", SwingConstants.CENTER);
        lblOrders.setFont(new Font("Segoe UI", Font.BOLD, 14));
        rightPanel.add(lblOrders, BorderLayout.NORTH);

        ordersTableModel = new DefaultTableModel(new String[]{"Order ID", "Table", "Status", "Items", "Total ($)"}, 0);
        JTable ordersTable = new JTable(ordersTableModel);
        ordersTable.setRowHeight(25);
        rightPanel.add(new JScrollPane(ordersTable), BorderLayout.CENTER);

        JPanel btnBar = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnRefresh = new JButton("Refresh Statuses");
        btnRefresh.addActionListener(e -> refreshAll());
        btnBar.add(btnRefresh);
        rightPanel.add(btnBar, BorderLayout.SOUTH);

        splitPane.setLeftComponent(leftPanel);
        splitPane.setRightComponent(rightPanel);
        mainPanel.add(splitPane, BorderLayout.CENTER);

        refreshAll();
    }

    private void refreshAll() {
        refreshTablesGrid();
        refreshOrdersTable();
    }

    private void refreshTablesGrid() {
        tablesPanel.removeAll();
        for (RestaurantTable t : service.getTables()) {
            JPanel card = new JPanel(new BorderLayout(5, 5));
            card.setBorder(BorderFactory.createLineBorder(Color.GRAY, 2));

            Color statusColor;
            if (t.getStatus() == RestaurantTable.TableStatus.FREE) {
                statusColor = new Color(46, 204, 113); // Green
            } else if (t.getStatus() == RestaurantTable.TableStatus.RESERVED) {
                statusColor = new Color(241, 196, 15); // Yellow/Orange
            } else {
                statusColor = new Color(231, 76, 60); // Red
            }

            card.setBackground(statusColor);

            JLabel lblNum = new JLabel("Table " + t.getTableNumber(), SwingConstants.CENTER);
            lblNum.setFont(new Font("Segoe UI", Font.BOLD, 16));
            lblNum.setForeground(Color.WHITE);

            JLabel lblCap = new JLabel("Cap: " + t.getCapacity() + " | " + t.getStatus(), SwingConstants.CENTER);
            lblCap.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            lblCap.setForeground(Color.WHITE);

            JPanel info = new JPanel(new GridLayout(2, 1));
            info.setOpaque(false);
            info.add(lblNum);
            info.add(lblCap);
            card.add(info, BorderLayout.CENTER);

            JPanel btnCard = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 4));
            btnCard.setOpaque(false);

            if (t.getStatus() == RestaurantTable.TableStatus.FREE) {
                JButton btnOrder = new JButton("Take Order");
                btnOrder.addActionListener(e -> openTakeOrderDialog(t));
                JButton btnReserve = new JButton("Reserve");
                btnReserve.addActionListener(e -> openReserveDialog(t));
                btnCard.add(btnOrder);
                btnCard.add(btnReserve);
            } else if (t.getStatus() == RestaurantTable.TableStatus.RESERVED) {
                JButton btnOrder = new JButton("Seat & Order");
                btnOrder.addActionListener(e -> openTakeOrderDialog(t));
                JButton btnFree = new JButton("Cancel/Free");
                btnFree.addActionListener(e -> {
                    service.freeTable(t.getTableId());
                    refreshAll();
                });
                btnCard.add(btnOrder);
                btnCard.add(btnFree);
            } else { // OCCUPIED
                JButton btnAddMore = new JButton("Add Items");
                btnAddMore.addActionListener(e -> openTakeOrderDialog(t));
                btnCard.add(btnAddMore);
            }

            card.add(btnCard, BorderLayout.SOUTH);
            tablesPanel.add(card);
        }
        tablesPanel.revalidate();
        tablesPanel.repaint();
    }

    private void refreshOrdersTable() {
        ordersTableModel.setRowCount(0);
        for (Order o : service.getAllOrders()) {
            if (o.getStatus() != Order.OrderStatus.BILLED && o.getStatus() != Order.OrderStatus.CANCELLED) {
                StringBuilder itemsSummary = new StringBuilder();
                for (OrderItem oi : o.getItems()) {
                    if (itemsSummary.length() > 0) itemsSummary.append(", ");
                    itemsSummary.append(oi.getMenuItem().getName()).append(" x").append(oi.getQuantity());
                }
                ordersTableModel.addRow(new Object[]{
                        o.getOrderId(),
                        o.getTableId(),
                        o.getStatus(),
                        itemsSummary.toString(),
                        String.format("%.2f", o.calculateTotal())
                });
            }
        }
    }

    private void openReserveDialog(RestaurantTable table) {
        JTextField txtName = new JTextField();
        JTextField txtPhone = new JTextField();

        Object[] fields = {
                "Table Number: " + table.getTableNumber(),
                "Customer Name:", txtName,
                "Customer Phone:", txtPhone
        };

        int option = JOptionPane.showConfirmDialog(this, fields, "Reserve Table #" + table.getTableNumber(), JOptionPane.OK_CANCEL_OPTION);
        if (option == JOptionPane.OK_OPTION) {
            String name = txtName.getText().trim();
            String phone = txtPhone.getText().trim();
            if (name.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Customer name is required.");
                return;
            }
            try {
                service.reserveTable(table.getTableId(), name, phone, LocalDateTime.now());
                refreshAll();
                JOptionPane.showMessageDialog(this, "Table #" + table.getTableNumber() + " reserved successfully!");
            } catch (TableNotAvailableException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Reservation Conflict", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void openTakeOrderDialog(RestaurantTable table) {
        JDialog orderDialog = new JDialog(this, "Place Order - Table #" + table.getTableNumber(), true);
        orderDialog.setSize(600, 450);
        orderDialog.setLocationRelativeTo(this);

        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));

        DefaultTableModel cartModel = new DefaultTableModel(new String[]{"Item ID", "Name", "Price ($)", "Qty", "Subtotal ($)"}, 0);
        JTable cartTable = new JTable(cartModel);

        List<OrderItem> selectedItems = new ArrayList<>();

        // Top Selection Bar
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        JComboBox<MenuItem> comboMenu = new JComboBox<>(service.getMenuItems().toArray(new MenuItem[0]));
        JSpinner spinQty = new JSpinner(new SpinnerNumberModel(1, 1, 20, 1));
        JButton btnAddCart = new JButton("Add To Order");

        topPanel.add(new JLabel("Select Menu Item:"));
        topPanel.add(comboMenu);
        topPanel.add(new JLabel("Qty:"));
        topPanel.add(spinQty);
        topPanel.add(btnAddCart);

        panel.add(topPanel, BorderLayout.NORTH);
        panel.add(new JScrollPane(cartTable), BorderLayout.CENTER);

        // Bottom Actions
        JPanel bottomPanel = new JPanel(new BorderLayout());
        JLabel lblTotal = new JLabel("Total: $0.00");
        lblTotal.setFont(new Font("Segoe UI", Font.BOLD, 16));

        JButton btnSubmit = new JButton("SUBMIT ORDER TO KITCHEN");
        btnSubmit.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnSubmit.setBackground(new Color(46, 204, 113));
        btnSubmit.setForeground(Color.WHITE);

        bottomPanel.add(lblTotal, BorderLayout.WEST);
        bottomPanel.add(btnSubmit, BorderLayout.EAST);
        panel.add(bottomPanel, BorderLayout.SOUTH);

        btnAddCart.addActionListener(e -> {
            MenuItem selectedMenu = (MenuItem) comboMenu.getSelectedItem();
            if (selectedMenu != null) {
                if (!selectedMenu.isAvailable()) {
                    JOptionPane.showMessageDialog(orderDialog, "Selected item is currently marked unavailable!", "Item Unavailable", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                int qty = (int) spinQty.getValue();
                boolean exists = false;
                for (OrderItem oi : selectedItems) {
                    if (oi.getMenuItem().getItemId().equalsIgnoreCase(selectedMenu.getItemId())) {
                        oi.setQuantity(oi.getQuantity() + qty);
                        exists = true;
                        break;
                    }
                }
                if (!exists) {
                    selectedItems.add(new OrderItem(selectedMenu, qty));
                }

                // refresh cart table
                cartModel.setRowCount(0);
                double total = 0;
                for (OrderItem oi : selectedItems) {
                    cartModel.addRow(new Object[]{
                            oi.getMenuItem().getItemId(),
                            oi.getMenuItem().getName(),
                            String.format("%.2f", oi.getMenuItem().getPrice()),
                            oi.getQuantity(),
                            String.format("%.2f", oi.getSubtotal())
                    });
                    total += oi.getSubtotal();
                }
                lblTotal.setText(String.format("Total: $%.2f", total));
            }
        });

        btnSubmit.addActionListener(e -> {
            if (selectedItems.isEmpty()) {
                JOptionPane.showMessageDialog(orderDialog, "Please add at least one item to the order.", "Empty Order", JOptionPane.WARNING_MESSAGE);
                return;
            }
            try {
                Order order = service.createOrder(table.getTableId(), waiterUser.getUserId(), selectedItems);
                orderDialog.dispose();
                refreshAll();
                JOptionPane.showMessageDialog(this, "Order #" + order.getOrderId() + " submitted to kitchen successfully!");
            } catch (TableNotAvailableException | ItemNotAvailableException ex) {
                JOptionPane.showMessageDialog(orderDialog, ex.getMessage(), "Order Error", JOptionPane.ERROR_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(orderDialog, "Failed to place order: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        orderDialog.setContentPane(panel);
        orderDialog.setVisible(true);
    }
}
