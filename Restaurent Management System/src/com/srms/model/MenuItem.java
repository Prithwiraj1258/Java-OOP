package com.srms.model;

import java.io.Serializable;

public class MenuItem implements Serializable {
    private static final long serialVersionUID = 1L;

    private String itemId;
    private String name;
    private String category; // Appetizer, Main Course, Beverage, Dessert
    private double price;
    private boolean available;

    // Overloaded Constructor 1: Defaults available to true
    public MenuItem(String itemId, String name, String category, double price) {
        this(itemId, name, category, price, true);
    }

    // Overloaded Constructor 2: Explicit available parameter
    public MenuItem(String itemId, String name, String category, double price, boolean available) {
        this.itemId = itemId;
        this.name = name;
        this.category = category;
        setPrice(price);
        this.available = available;
    }

    public String getItemId() {
        return itemId;
    }

    public void setItemId(String itemId) {
        this.itemId = itemId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        if (price < 0) {
            throw new IllegalArgumentException("Price cannot be negative.");
        }
        this.price = price;
    }

    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }

    public void markAvailability(boolean status) {
        this.available = status;
    }

    public void updatePrice(double newPrice) {
        setPrice(newPrice);
    }

    @Override
    public String toString() {
        return name + " (" + category + ") - $" + String.format("%.2f", price) + (available ? "" : " [UNAVAILABLE]");
    }
}
