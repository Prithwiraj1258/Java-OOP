package com.srms.model;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.util.Collection;

public class InventoryReport implements Reportable {
    private static final long serialVersionUID = 1L;

    private Collection<InventoryItem> inventoryItems;

    public InventoryReport(Collection<InventoryItem> inventoryItems) {
        this.inventoryItems = inventoryItems;
    }

    @Override
    public String generateReport() {
        StringBuilder sb = new StringBuilder();
        sb.append("================= INVENTORY MONITOR REPORT =================\n");
        sb.append("Generated On: ").append(LocalDateTime.now()).append("\n");
        sb.append("------------------------------------------------------------\n");
        sb.append(String.format("%-10s %-20s %-12s %-12s %-10s\n", "Item ID", "Item Name", "Quantity", "Reorder Lvl", "Status"));
        sb.append("------------------------------------------------------------\n");

        int lowStockCount = 0;
        if (inventoryItems != null && !inventoryItems.isEmpty()) {
            for (InventoryItem item : inventoryItems) {
                boolean isLow = item.checkReorderStatus();
                if (isLow) lowStockCount++;
                String statusStr = isLow ? "LOW STOCK!" : "OK";
                sb.append(String.format("%-10s %-20s %-12s %-12s %-10s\n",
                        item.getItemId(),
                        item.getName(),
                        String.format("%.2f %s", item.getQuantity(), item.getUnit()),
                        String.format("%.2f %s", item.getReorderLevel(), item.getUnit()),
                        statusStr));
            }
        } else {
            sb.append("No inventory items found.\n");
        }

        sb.append("------------------------------------------------------------\n");
        sb.append("Total Items Monitored: ").append(inventoryItems != null ? inventoryItems.size() : 0).append("\n");
        sb.append("Items Needing Reorder: ").append(lowStockCount).append("\n");
        sb.append("============================================================\n");
        return sb.toString();
    }

    @Override
    public void exportReport(String filePath) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(filePath))) {
            writer.println(generateReport());
        } catch (IOException e) {
            System.err.println("Error exporting inventory report: " + e.getMessage());
        }
    }
}
