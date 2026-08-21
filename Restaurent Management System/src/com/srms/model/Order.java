package com.srms.model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Order implements Serializable {
    private static final long serialVersionUID = 1L;

    public enum OrderStatus {
        PLACED,
        PREPARING,
        SERVED,
        BILLED,
        CANCELLED
    }

    private String orderId;
    private String tableId;
    private String waiterId;
    private LocalDateTime orderTime;
    private OrderStatus status;
    private List<OrderItem> items;

    public Order(String orderId, String tableId, String waiterId) {
        this.orderId = orderId;
        this.tableId = tableId;
        this.waiterId = waiterId;
        this.orderTime = LocalDateTime.now();
        this.status = OrderStatus.PLACED;
        this.items = new ArrayList<>();
    }

    public String getOrderId() {
        return orderId;
    }

    public String getTableId() {
        return tableId;
    }

    public String getWaiterId() {
        return waiterId;
    }

    public LocalDateTime getOrderTime() {
        return orderTime;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public void setStatus(OrderStatus status) {
        this.status = status;
    }

    public List<OrderItem> getItems() {
        return Collections.unmodifiableList(items);
    }

    public void addItem(MenuItem menuItem, int quantity) {
        if (!menuItem.isAvailable()) {
            throw new IllegalStateException("Item " + menuItem.getName() + " is currently unavailable.");
        }
        for (OrderItem item : items) {
            if (item.getMenuItem().getItemId().equals(menuItem.getItemId())) {
                item.setQuantity(item.getQuantity() + quantity);
                return;
            }
        }
        items.add(new OrderItem(menuItem, quantity));
    }

    public boolean removeItem(String menuItemId) {
        return items.removeIf(item -> item.getMenuItem().getItemId().equals(menuItemId));
    }

    public double calculateTotal() {
        double total = 0;
        for (OrderItem item : items) {
            total += item.getSubtotal();
        }
        return total;
    }

    @Override
    public String toString() {
        return "Order #" + orderId + " [Table: " + tableId + "] Status: " + status + " Total: $" + String.format("%.2f", calculateTotal());
    }
}
