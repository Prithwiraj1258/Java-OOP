package com.srms.model;

import java.io.Serializable;

public class RestaurantTable implements Serializable {
    private static final long serialVersionUID = 1L;

    public enum TableStatus {
        FREE,
        RESERVED,
        OCCUPIED
    }

    private String tableId;
    private int tableNumber;
    private int capacity;
    private TableStatus status;

    public RestaurantTable(String tableId, int tableNumber, int capacity) {
        this.tableId = tableId;
        this.tableNumber = tableNumber;
        this.capacity = capacity;
        this.status = TableStatus.FREE;
    }

    public String getTableId() {
        return tableId;
    }

    public void setTableId(String tableId) {
        this.tableId = tableId;
    }

    public int getTableNumber() {
        return tableNumber;
    }

    public void setTableNumber(int tableNumber) {
        this.tableNumber = tableNumber;
    }

    public int getCapacity() {
        return capacity;
    }

    public void setCapacity(int capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("Capacity must be greater than 0.");
        }
        this.capacity = capacity;
    }

    public TableStatus getStatus() {
        return status;
    }

    public void setStatus(TableStatus status) {
        this.status = status;
    }

    public void reserveTable() {
        this.status = TableStatus.RESERVED;
    }

    public void occupyTable() {
        this.status = TableStatus.OCCUPIED;
    }

    public void freeTable() {
        this.status = TableStatus.FREE;
    }

    @Override
    public String toString() {
        return "Table #" + tableNumber + " (Cap: " + capacity + ") [" + status + "]";
    }
}
