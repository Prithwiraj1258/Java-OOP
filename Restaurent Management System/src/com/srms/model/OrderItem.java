package com.srms.model;

import java.io.Serializable;

public class OrderItem implements Serializable {
    private static final long serialVersionUID = 1L;

    private MenuItem menuItem;
    private int quantity;
    private double subtotal;

    public OrderItem(MenuItem menuItem, int quantity) {
        if (menuItem == null) {
            throw new IllegalArgumentException("Menu item cannot be null.");
        }
        this.menuItem = menuItem;
        setQuantity(quantity);
    }

    public MenuItem getMenuItem() {
        return menuItem;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than zero.");
        }
        this.quantity = quantity;
        computeSubtotal();
    }

    public double computeSubtotal() {
        this.subtotal = menuItem.getPrice() * quantity;
        return this.subtotal;
    }

    public double getSubtotal() {
        return computeSubtotal();
    }

    @Override
    public String toString() {
        return menuItem.getName() + " x" + quantity + " = $" + String.format("%.2f", getSubtotal());
    }
}
