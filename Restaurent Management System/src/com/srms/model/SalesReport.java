package com.srms.model;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.util.List;

public class SalesReport implements Reportable {
    private static final long serialVersionUID = 1L;

    private List<Bill> paidBills;

    public SalesReport(List<Bill> paidBills) {
        this.paidBills = paidBills;
    }

    @Override
    public String generateReport() {
        StringBuilder sb = new StringBuilder();
        sb.append("=================== DAILY SALES REPORT ===================\n");
        sb.append("Generated On: ").append(LocalDateTime.now()).append("\n");
        sb.append("Total Completed Transactions: ").append(paidBills != null ? paidBills.size() : 0).append("\n");
        sb.append("----------------------------------------------------------\n");
        
        double grossSales = 0;
        double totalDiscounts = 0;
        double totalTax = 0;
        double netRevenue = 0;

        if (paidBills != null && !paidBills.isEmpty()) {
            sb.append(String.format("%-10s %-12s %-12s %-12s %-12s\n", "Bill ID", "Subtotal", "Discount", "Tax", "Total"));
            for (Bill bill : paidBills) {
                grossSales += bill.getSubtotal();
                totalDiscounts += bill.getDiscountAmount();
                totalTax += bill.getTaxAmount();
                netRevenue += bill.getFinalTotal();

                sb.append(String.format("%-10s $%--11.2f $%--11.2f $%--11.2f $%--11.2f\n",
                        bill.getBillId(), bill.getSubtotal(), bill.getDiscountAmount(), bill.getTaxAmount(), bill.getFinalTotal()));
            }
        } else {
            sb.append("No completed sales transactions recorded yet.\n");
        }

        sb.append("----------------------------------------------------------\n");
        sb.append(String.format("Gross Sales:     $%10.2f\n", grossSales));
        sb.append(String.format("Total Discounts: -$%10.2f\n", totalDiscounts));
        sb.append(String.format("Total Tax:       $%10.2f\n", totalTax));
        sb.append(String.format("NET REVENUE:     $%10.2f\n", netRevenue));
        sb.append("==========================================================\n");
        return sb.toString();
    }

    @Override
    public void exportReport(String filePath) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(filePath))) {
            writer.println(generateReport());
        } catch (IOException e) {
            System.err.println("Error exporting sales report: " + e.getMessage());
        }
    }
}
