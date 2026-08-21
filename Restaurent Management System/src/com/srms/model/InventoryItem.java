package com.srms.model;

import java.io.Serializable;

public class InventoryItem implements Serializable {
    private static final long serialVersionUID = 1L;

    private String itemId;
    private String name;
    private double quantity;
    private String unit; // kg, liters, pcs, etc.
    private double reorderLevel;

    // Overloaded Constructor 1: Default reorder level set to 10
    public InventoryItem(String itemId, String name, double quantity, String unit) {
        this(itemId, name, quantity, unit, 10.0);
    }

    // Overloaded Constructor 2: Full details
    public InventoryItem(String itemId, String name, double quantity, String unit, double reorderLevel) {
        this.itemId = itemId;
        this.name = name;
        setQuantity(quantity);
        this.unit = unit;
        setReorderLevel(reorderLevel);
    }

    public String getItemId() {
        return itemId;
    }

    public String getName() {
        return name;
    }

    public double getQuantity() {
        return quantity;
    }

    public void setQuantity(double quantity) {
        if (quantity < 0) {
            throw new IllegalArgumentException("Quantity cannot be negative.");
        }
        this.quantity = quantity;
    }

    public String getUnit() {
        return unit;
    }

    public double getReorderLevel() {
        return reorderLevel;
    }

    public void setReorderLevel(double reorderLevel) {
        if (reorderLevel < 0) {
            throw new IllegalArgumentException("Reorder level cannot be negative.");
        }
        this.reorderLevel = reorderLevel;
    }

    public void updateStock(double amount) {
        if (this.quantity + amount < 0) {
            throw new IllegalArgumentException("Stock deduction exceeds current quantity.");
        }
        this.quantity += amount;
    }

    public boolean checkReorderStatus() {
        return quantity <= reorderLevel;
    }

    @Override
    public String toString() {
        return name + " (" + itemId + "): " + String.format("%.2f", quantity) + " " + unit + (checkReorderStatus() ? " [LOW STOCK ALERT!]" : "");
    }
}
