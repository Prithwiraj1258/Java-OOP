package com.srms.ui;

import com.srms.exception.InvalidOrderException;
import com.srms.model.*;
import com.srms.service.RestaurantService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class CashierDashboard extends JFrame {
    private RestaurantService service;
    private Cashier cashierUser;

    private DefaultTableModel ordersTableModel;
    private DefaultTableModel billsTableModel;

    public CashierDashboard(RestaurantService service, Cashier cashierUser) {
        this.service = service;
        this.cashierUser = cashierUser;

        setTitle("SRMS - Cashier Billing Dashboard (" + cashierUser.getName() + ")");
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

        JLabel lblTitle = new JLabel("CASHIER DASHBOARD - Billing, Payments & Receipts");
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

        // Center split pane: Left (Served Orders ready to bill), Right (Generated Bills history)
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        splitPane.setDividerLocation(480);

        // Left Panel (Served Orders Ready to Bill)
        JPanel leftPanel = new JPanel(new BorderLayout(10, 10));
        leftPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        JLabel lblOrders = new JLabel("Served Orders Ready for Billing", SwingConstants.CENTER);
        lblOrders.setFont(new Font("Segoe UI", Font.BOLD, 14));
        leftPanel.add(lblOrders, BorderLayout.NORTH);

        ordersTableModel = new DefaultTableModel(new String[]{"Order ID", "Table", "Status", "Total ($)"}, 0);
        JTable ordersTable = new JTable(ordersTableModel);
        ordersTable.setRowHeight(25);
        leftPanel.add(new JScrollPane(ordersTable), BorderLayout.CENTER);

        JButton btnGenerateBill = new JButton("GENERATE BILL & PROCESS PAYMENT");
        btnGenerateBill.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnGenerateBill.setBackground(new Color(108, 92, 231));
        btnGenerateBill.setForeground(Color.WHITE);
        leftPanel.add(btnGenerateBill, BorderLayout.SOUTH);

        // Right Panel (Bills & Receipts history)
        JPanel rightPanel = new JPanel(new BorderLayout(10, 10));
        rightPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        JLabel lblBills = new JLabel("Generated Bills & Receipts", SwingConstants.CENTER);
        lblBills.setFont(new Font("Segoe UI", Font.BOLD, 14));
        rightPanel.add(lblBills, BorderLayout.NORTH);

        billsTableModel = new DefaultTableModel(new String[]{"Bill ID", "Order ID", "Total ($)", "Payment Status", "Method"}, 0);
        JTable billsTable = new JTable(billsTableModel);
        billsTable.setRowHeight(25);
        rightPanel.add(new JScrollPane(billsTable), BorderLayout.CENTER);

        JPanel rightBtnBar = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnViewReceipt = new JButton("View Receipt");
        JButton btnRefresh = new JButton("Refresh");

        rightBtnBar.add(btnViewReceipt);
        rightBtnBar.add(btnRefresh);
        rightPanel.add(rightBtnBar, BorderLayout.SOUTH);

        splitPane.setLeftComponent(leftPanel);
        splitPane.setRightComponent(rightPanel);
        mainPanel.add(splitPane, BorderLayout.CENTER);

        btnGenerateBill.addActionListener(e -> {
            int row = ordersTable.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this, "Select an order ready for billing first.");
                return;
            }
            String orderId = (String) ordersTableModel.getValueAt(row, 0);
            openBillingPaymentModal(orderId);
        });

        btnViewReceipt.addActionListener(e -> {
            int row = billsTable.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this, "Select a bill from the table first.");
                return;
            }
            String billId = (String) billsTableModel.getValueAt(row, 0);
            for (Bill b : service.getBills()) {
                if (b.getBillId().equalsIgnoreCase(billId)) {
                    displayReceiptModal(b);
                    break;
                }
            }
        });

        btnRefresh.addActionListener(e -> refreshTables());

        refreshTables();
    }

    private void refreshTables() {
        ordersTableModel.setRowCount(0);
        for (Order o : service.getAllOrders()) {
            if (o.getStatus() == Order.OrderStatus.SERVED || o.getStatus() == Order.OrderStatus.PREPARING || o.getStatus() == Order.OrderStatus.PLACED) {
                ordersTableModel.addRow(new Object[]{
                        o.getOrderId(),
                        o.getTableId(),
                        o.getStatus(),
                        String.format("%.2f", o.calculateTotal())
                });
            }
        }

        billsTableModel.setRowCount(0);
        for (Bill b : service.getBills()) {
            billsTableModel.addRow(new Object[]{
                    b.getBillId(),
                    b.getOrder().getOrderId(),
                    String.format("%.2f", b.getFinalTotal()),
                    b.getPaymentStatus(),
                    b.getPaymentMethod() != null ? b.getPaymentMethod() : "N/A"
            });
        }
    }

    private void openBillingPaymentModal(String orderId) {
        Order targetOrder = null;
        for (Order o : service.getAllOrders()) {
            if (o.getOrderId().equalsIgnoreCase(orderId)) {
                targetOrder = o;
                break;
            }
        }
        if (targetOrder == null) return;

        JDialog dialog = new JDialog(this, "Process Bill for Order #" + orderId, true);
        dialog.setSize(550, 480);
        dialog.setLocationRelativeTo(this);

        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));

        double subtotal = targetOrder.calculateTotal();

        JPanel calcPanel = new JPanel(new GridLayout(6, 2, 10, 10));
        calcPanel.add(new JLabel("Order Subtotal:"));
        JLabel lblSub = new JLabel(String.format("$%.2f", subtotal));
        lblSub.setFont(new Font("Segoe UI", Font.BOLD, 14));
        calcPanel.add(lblSub);

        calcPanel.add(new JLabel("Discount Amount ($):"));
        JTextField txtDiscount = new JTextField("0.00");
        calcPanel.add(txtDiscount);

        calcPanel.add(new JLabel("Tax Rate (%):"));
        JTextField txtTax = new JTextField("5.0");
        calcPanel.add(txtTax);

        calcPanel.add(new JLabel("Payment Method:"));
        JComboBox<String> comboMethod = new JComboBox<>(new String[]{"Cash Payment", "Card Payment", "Mobile Payment"});
        calcPanel.add(comboMethod);

        calcPanel.add(new JLabel("Payment Detail / Tendered:"));
        JTextField txtDetail = new JTextField(); // cash tendered or card last 4 or mobile ref
        calcPanel.add(txtDetail);

        JLabel lblFinal = new JLabel("Final Amount Due: $" + String.format("%.2f", subtotal * 1.05));
        lblFinal.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblFinal.setForeground(new Color(46, 204, 113));
        calcPanel.add(lblFinal);

        panel.add(calcPanel, BorderLayout.CENTER);

        JButton btnProcess = new JButton("PROCESS PAYMENT & PRINT RECEIPT");
        btnProcess.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnProcess.setBackground(new Color(46, 204, 113));
        btnProcess.setForeground(Color.WHITE);
        panel.add(btnProcess, BorderLayout.SOUTH);

        txtDiscount.addActionListener(e -> updateFinalCalc(subtotal, txtDiscount, txtTax, lblFinal));
        txtTax.addActionListener(e -> updateFinalCalc(subtotal, txtDiscount, txtTax, lblFinal));

        btnProcess.addActionListener(e -> {
            try {
                double discount = Double.parseDouble(txtDiscount.getText().trim());
                double taxRatePct = Double.parseDouble(txtTax.getText().trim());
                double taxRate = taxRatePct / 100.0;

                Bill bill = service.generateBill(orderId, taxRate, discount);

                String methodStr = (String) comboMethod.getSelectedItem();
                Payable payable = null;

                if ("Cash Payment".equals(methodStr)) {
                    double cash = Double.parseDouble(txtDetail.getText().trim());
                    payable = new CashPayment(cash);
                } else if ("Card Payment".equals(methodStr)) {
                    String cardLastFour = txtDetail.getText().trim();
                    payable = new CardPayment(cardLastFour, "TXN" + System.currentTimeMillis());
                } else if ("Mobile Payment".equals(methodStr)) {
                    payable = new MobilePayment("bKash/Nagad", "01700000000", txtDetail.getText().trim());
                }

                if (payable != null) {
                    boolean success = service.processBillPayment(bill.getBillId(), payable);
                    if (success) {
                        dialog.dispose();
                        refreshTables();
                        if (payable instanceof CashPayment) {
                            CashPayment cp = (CashPayment) payable;
                            JOptionPane.showMessageDialog(this, "Payment successful! Change due: $" + String.format("%.2f", cp.getChangeDue()));
                        } else {
                            JOptionPane.showMessageDialog(this, "Payment successful!");
                        }
                        displayReceiptModal(bill);
                    } else {
                        JOptionPane.showMessageDialog(dialog, "Payment failed! Insufficient cash tendered or invalid payment details.", "Payment Error", JOptionPane.ERROR_MESSAGE);
                    }
                }
            } catch (InvalidOrderException ex) {
                JOptionPane.showMessageDialog(dialog, ex.getMessage(), "Billing Error", JOptionPane.ERROR_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "Invalid payment input: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        dialog.setContentPane(panel);
        dialog.setVisible(true);
    }

    private void updateFinalCalc(double subtotal, JTextField txtDiscount, JTextField txtTax, JLabel lblFinal) {
        try {
            double disc = Double.parseDouble(txtDiscount.getText().trim());
            double tax = Double.parseDouble(txtTax.getText().trim()) / 100.0;
            double net = Math.max(0, subtotal - disc);
            double total = net + (net * tax);
            lblFinal.setText(String.format("Final Amount Due: $%.2f", total));
        } catch (Exception ignored) {}
    }

    private void displayReceiptModal(Bill bill) {
        JDialog receiptDialog = new JDialog(this, "Receipt - Bill #" + bill.getBillId(), true);
        receiptDialog.setSize(500, 520);
        receiptDialog.setLocationRelativeTo(this);

        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));

        JTextArea txtReceipt = new JTextArea(bill.generateReceipt());
        txtReceipt.setFont(new Font("Monospaced", Font.PLAIN, 13));
        txtReceipt.setEditable(false);
        panel.add(new JScrollPane(txtReceipt), BorderLayout.CENTER);

        JButton btnClose = new JButton("Close Receipt");
        btnClose.addActionListener(e -> receiptDialog.dispose());
        panel.add(btnClose, BorderLayout.SOUTH);

        receiptDialog.setContentPane(panel);
        receiptDialog.setVisible(true);
    }
}
