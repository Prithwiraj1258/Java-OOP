package com.srms.test;

import com.srms.exception.*;
import com.srms.model.*;
import com.srms.repository.DataRepository;
import com.srms.service.RestaurantService;

import java.io.File;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class TestRunner {
    public static void main(String[] args) {
        System.out.println("==========================================================");
        System.out.println("  SRMS OOP VERIFICATION & INTEGRATION TEST SUITE RUNNER  ");
        System.out.println("==========================================================");

        int passed = 0;
        int failed = 0;

        // Test 1: Inheritance & Polymorphism on User Hierarchy
        try {
            User admin = new Admin("TEST_ADM", "Admin User", "adm@test.com", "pass", "E01");
            User waiter = new Waiter("TEST_WTR", "Waiter User", "wtr@test.com", "pass", "E02");
            User chef = new Chef("TEST_CHF", "Chef User", "chf@test.com", "pass", "E03");
            User cashier = new Cashier("TEST_CSH", "Cashier User", "csh@test.com", "pass", "E04");

            assert admin.getRole().equals("Admin");
            assert waiter.getRole().equals("Waiter");
            assert chef.getRole().equals("Chef");
            assert cashier.getRole().equals("Cashier");

            admin.showDashboard();
            waiter.showDashboard();
            chef.showDashboard();
            cashier.showDashboard();

            System.out.println("[PASS] Test 1: User Hierarchy & Polymorphic Dashboards");
            passed++;
        } catch (Throwable t) {
            System.err.println("[FAIL] Test 1: " + t.getMessage());
            failed++;
        }

        // Test 2: MenuItem Constructor Overloading & Encapsulation Validation
        try {
            MenuItem m1 = new MenuItem("TM01", "Burger", "Main", 10.00); // Overloaded constructor 1
            MenuItem m2 = new MenuItem("TM02", "Salad", "Appetizer", 8.00, false); // Overloaded constructor 2

            assert m1.isAvailable() == true;
            assert m2.isAvailable() == false;

            try {
                m1.setPrice(-5.0); // Should throw IllegalArgumentException
                System.err.println("[FAIL] Test 2: Negative price check failed to throw exception!");
                failed++;
            } catch (IllegalArgumentException e) {
                System.out.println("[PASS] Test 2: MenuItem Overloading & Encapsulation Validation");
                passed++;
            }
        } catch (Throwable t) {
            System.err.println("[FAIL] Test 2: " + t.getMessage());
            failed++;
        }

        // Test 3: RestaurantTable & Reservation Management
        try {
            RestaurantTable table = new RestaurantTable("TT1", 10, 4);
            assert table.getStatus() == RestaurantTable.TableStatus.FREE;
            table.reserveTable();
            assert table.getStatus() == RestaurantTable.TableStatus.RESERVED;
            table.occupyTable();
            assert table.getStatus() == RestaurantTable.TableStatus.OCCUPIED;
            table.freeTable();
            assert table.getStatus() == RestaurantTable.TableStatus.FREE;

            Reservation res = new Reservation("R01", "John Doe", "555-1234", LocalDateTime.now(), "TT1");
            assert res.isConfirmed() == true;

            System.out.println("[PASS] Test 3: Table State & Reservation Object");
            passed++;
        } catch (Throwable t) {
            System.err.println("[FAIL] Test 3: " + t.getMessage());
            failed++;
        }

        // Test 4: Composition - Order owns OrderItems & Subtotal Math
        try {
            MenuItem m1 = new MenuItem("TM10", "Pizza", "Main Course", 15.00, true);
            MenuItem m2 = new MenuItem("TM11", "Coke", "Beverage", 3.00, true);

            Order order = new Order("ORD99", "TT1", "TEST_WTR");
            order.addItem(m1, 2); // 15 * 2 = 30
            order.addItem(m2, 3); // 3 * 3 = 9

            double total = order.calculateTotal(); // 39.00
            assert Math.abs(total - 39.00) < 0.001 : "Total should be 39.00 but got " + total;

            System.out.println("[PASS] Test 4: Order & OrderItem Composition & Calculations");
            passed++;
        } catch (Throwable t) {
            System.err.println("[FAIL] Test 4: " + t.getMessage());
            failed++;
        }

        // Test 5: Polymorphism via Payable Interface & Bill Math
        try {
            MenuItem m1 = new MenuItem("TM20", "Steak", "Main Course", 20.00, true);
            Order order = new Order("ORD100", "TT2", "TEST_WTR");
            order.addItem(m1, 2); // 40.00

            Bill bill = new Bill("B100", order, 0.10, 5.00); // 10% tax, $5 discount
            // Subtotal: 40.00
            // After discount: 35.00
            // Tax 10%: 3.50
            // Final total: 38.50
            assert Math.abs(bill.getFinalTotal() - 38.50) < 0.001 : "Expected 38.50 but got " + bill.getFinalTotal();

            Payable cash = new CashPayment(50.00);
            boolean paid = bill.processPayment(cash);
            assert paid == true;
            assert bill.getPaymentStatus() == Bill.PaymentStatus.PAID;
            assert Math.abs(((CashPayment) cash).getChangeDue() - 11.50) < 0.001;

            System.out.println("[PASS] Test 5: Payable Interface & Polymorphic Bill Processing");
            passed++;
        } catch (Throwable t) {
            System.err.println("[FAIL] Test 5: " + t.getMessage());
            failed++;
        }

        // Test 6: InventoryItem HashMap Lookup & Reorder Stock Alerts
        try {
            InventoryItem item = new InventoryItem("INV99", "Cheese", 12.0, "kg", 15.0); // low stock since 12 <= 15
            assert item.checkReorderStatus() == true;
            item.updateStock(10.0); // 22.0 kg
            assert item.checkReorderStatus() == false;

            System.out.println("[PASS] Test 6: InventoryItem Reorder Alerts & Stock Updates");
            passed++;
        } catch (Throwable t) {
            System.err.println("[FAIL] Test 6: " + t.getMessage());
            failed++;
        }

        // Test 7: Custom Exceptions in RestaurantService
        try {
            String testDataDir = System.getProperty("user.dir") + File.separator + "test_data";
            DataRepository repo = new DataRepository(testDataDir);
            RestaurantService service = new RestaurantService(repo);

            // Test DuplicateRecordException
            try {
                service.addUser(new Waiter("U002", "Duplicate Alex", "dup@test.com", "pass", "E002"));
                System.err.println("[FAIL] Test 7: DuplicateRecordException not thrown!");
                failed++;
            } catch (DuplicateRecordException e) {
                // Expected
            }

            // Test ItemNotAvailableException
            service.getMenuItems().get(0).setAvailable(false);
            List<OrderItem> items = new ArrayList<>();
            items.add(new OrderItem(service.getMenuItems().get(0), 1));
            try {
                service.createOrder("T1", "U002", items);
                System.err.println("[FAIL] Test 7: ItemNotAvailableException not thrown!");
                failed++;
            } catch (ItemNotAvailableException e) {
                // Expected
            }

            System.out.println("[PASS] Test 7: Custom Exceptions (DuplicateRecordException & ItemNotAvailableException)");
            passed++;
        } catch (Throwable t) {
            System.err.println("[FAIL] Test 7: " + t.getMessage());
            failed++;
        }

        // Test 8: Reportable Interface (SalesReport & InventoryReport)
        try {
            String testDataDir = System.getProperty("user.dir") + File.separator + "test_data";
            RestaurantService service = new RestaurantService(new DataRepository(testDataDir));

            String salesRep = service.generateSalesReport();
            String invRep = service.generateInventoryReport();

            assert salesRep.contains("DAILY SALES REPORT");
            assert invRep.contains("INVENTORY MONITOR REPORT");

            System.out.println("[PASS] Test 8: Reportable Interface (Sales & Inventory Reports)");
            passed++;
        } catch (Throwable t) {
            System.err.println("[FAIL] Test 8: " + t.getMessage());
            failed++;
        }

        System.out.println("----------------------------------------------------------");
        System.out.println("  SUMMARY: " + passed + " Passed, " + failed + " Failed.");
        System.out.println("==========================================================");

        if (failed > 0) {
            System.exit(1);
        }
    }
}
