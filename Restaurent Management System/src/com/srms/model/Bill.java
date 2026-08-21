package com.srms.model;

import java.io.Serializable;
import java.time.LocalDateTime;

public class Bill implements Serializable {
    private static final long serialVersionUID = 1L;

    public enum PaymentStatus {
        UNPAID,
        PAID
    }

    private String billId;
    private Order order;
    private double taxRate; // e.g. 0.05 for 5%
    private double discountAmount;
    private double subtotal;
    private double taxAmount;
    private double finalTotal;
    private PaymentStatus paymentStatus;
    private String paymentMethod;
    private LocalDateTime billTime;

    public Bill(String billId, Order order, double taxRate, double discountAmount) {
        this.billId = billId;
        this.order = order;
        this.taxRate = taxRate;
        this.discountAmount = discountAmount;
        this.paymentStatus = PaymentStatus.UNPAID;
        this.billTime = LocalDateTime.now();
        calculateBill();
    }

    public void calculateBill() {
        this.subtotal = order.calculateTotal();
        double afterDiscount = Math.max(0, subtotal - discountAmount);
        this.taxAmount = afterDiscount * taxRate;
        this.finalTotal = afterDiscount + taxAmount;
    }

    public String getBillId() {
        return billId;
    }

    public Order getOrder() {
        return order;
    }

    public double getTaxRate() {
        return taxRate;
    }

    public double getDiscountAmount() {
        return discountAmount;
    }

    public double getSubtotal() {
        return subtotal;
    }

    public double getTaxAmount() {
        return taxAmount;
    }

    public double getFinalTotal() {
        return finalTotal;
    }

    public PaymentStatus getPaymentStatus() {
        return paymentStatus;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public LocalDateTime getBillTime() {
        return billTime;
    }

    public boolean processPayment(Payable payable) {
        if (paymentStatus == PaymentStatus.PAID) {
            return true;
        }
        boolean success = payable.processPayment(finalTotal);
        if (success) {
            this.paymentStatus = PaymentStatus.PAID;
            this.paymentMethod = payable.getPaymentMethodName();
            this.order.setStatus(Order.OrderStatus.BILLED);
        }
        return success;
    }

    public String generateReceipt() {
        StringBuilder sb = new StringBuilder();
        sb.append("========= SMART RESTAURANT MANAGEMENT SYSTEM =========\n");
        sb.append("Bill ID: ").append(billId).append("\n");
        sb.append("Order ID: ").append(order.getOrderId()).append(" (Table: ").append(order.getTableId()).append(")\n");
        sb.append("Date: ").append(billTime.toString()).append("\n");
        sb.append("------------------------------------------------------\n");
        for (OrderItem item : order.getItems()) {
            sb.append(String.format("%-25s x%-2d  $%6.2f\n", item.getMenuItem().getName(), item.getQuantity(), item.getSubtotal()));
        }
        sb.append("------------------------------------------------------\n");
        sb.append(String.format("Subtotal:               $%6.2f\n", subtotal));
        sb.append(String.format("Discount:              -$%6.2f\n", discountAmount));
        sb.append(String.format("Tax (%.1f%%):            $%6.2f\n", taxRate * 100, taxAmount));
        sb.append("------------------------------------------------------\n");
        sb.append(String.format("TOTAL DUE:              $%6.2f\n", finalTotal));
        sb.append("Payment Status: ").append(paymentStatus);
        if (paymentStatus == PaymentStatus.PAID) {
            sb.append(" (").append(paymentMethod).append(")\n");
        } else {
            sb.append("\n");
        }
        sb.append("======================================================\n");
        return sb.toString();
    }
}
