package com.srms.service;

import com.srms.exception.*;
import com.srms.model.*;
import com.srms.repository.DataRepository;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

public class RestaurantService implements Serializable {
    private static final long serialVersionUID = 1L;

    private List<User> users;
    private List<MenuItem> menuItems;
    private List<RestaurantTable> tables;
    private List<Order> orders;
    private List<Bill> bills;
    private List<Reservation> reservations;
    private Map<String, InventoryItem> inventory; // HashMap<String, InventoryItem>

    private transient DataRepository repository;
    private transient User currentUser;

    public RestaurantService(DataRepository repository) {
        this.repository = repository;
        this.users = new ArrayList<>();
        this.menuItems = new ArrayList<>();
        this.tables = new ArrayList<>();
        this.orders = new ArrayList<>();
        this.bills = new ArrayList<>();
        this.reservations = new ArrayList<>();
        this.inventory = new HashMap<>();

        loadAllData();
        if (users.isEmpty()) {
            seedInitialData();
        }
    }

    public void setRepository(DataRepository repository) {
        this.repository = repository;
    }

    // --- Persistence ---
    public void saveAllData() {
        if (repository == null) return;
        repository.saveData("users.dat", users);
        repository.saveData("menu.dat", menuItems);
        repository.saveData("tables.dat", tables);
        repository.saveData("orders.dat", orders);
        repository.saveData("bills.dat", bills);
        repository.saveData("reservations.dat", reservations);
        repository.saveData("inventory.dat", inventory);
    }

    @SuppressWarnings("unchecked")
    public void loadAllData() {
        if (repository == null) return;
        List<User> loadedUsers = repository.loadData("users.dat", List.class);
        if (loadedUsers != null) users = loadedUsers;

        List<MenuItem> loadedMenu = repository.loadData("menu.dat", List.class);
        if (loadedMenu != null) menuItems = loadedMenu;

        List<RestaurantTable> loadedTables = repository.loadData("tables.dat", List.class);
        if (loadedTables != null) tables = loadedTables;

        List<Order> loadedOrders = repository.loadData("orders.dat", List.class);
        if (loadedOrders != null) orders = loadedOrders;

        List<Bill> loadedBills = repository.loadData("bills.dat", List.class);
        if (loadedBills != null) bills = loadedBills;

        List<Reservation> loadedReservations = repository.loadData("reservations.dat", List.class);
        if (loadedReservations != null) reservations = loadedReservations;

        Map<String, InventoryItem> loadedInventory = repository.loadData("inventory.dat", Map.class);
        if (loadedInventory != null) inventory = loadedInventory;
    }

    public void seedInitialData() {
        // Default Users
        users.add(new Admin("U001", "System Administrator", "admin@restaurant.com", "admin123", "EMP001"));
        users.add(new Waiter("U002", "Alex Waiter", "alex@restaurant.com", "pass123", "EMP002"));
        users.add(new Chef("U003", "Gordon Chef", "gordon@restaurant.com", "pass123", "EMP003"));
        users.add(new Cashier("U004", "Clara Cashier", "clara@restaurant.com", "pass123", "EMP004"));

        // Default Menu Items
        menuItems.add(new MenuItem("M001", "Classic Cheeseburger", "Main Course", 12.99, true));
        menuItems.add(new MenuItem("M002", "Grilled Chicken Caesar", "Main Course", 14.50, true));
        menuItems.add(new MenuItem("M003", "Garlic Butter Shrimp", "Appetizer", 10.99, true));
        menuItems.add(new MenuItem("M004", "Crispy French Fries", "Appetizer", 4.99, true));
        menuItems.add(new MenuItem("M005", "Iced Vanilla Latte", "Beverage", 4.50, true));
        menuItems.add(new MenuItem("M006", "Chocolate Lava Cake", "Dessert", 6.99, true));

        // Default Tables
        tables.add(new RestaurantTable("T1", 1, 2));
        tables.add(new RestaurantTable("T2", 2, 4));
        tables.add(new RestaurantTable("T3", 3, 4));
        tables.add(new RestaurantTable("T4", 4, 6));
        tables.add(new RestaurantTable("T5", 5, 8));

        // Default Inventory (HashMap stock by ID)
        inventory.put("INV001", new InventoryItem("INV001", "Burger Patties", 50, "pcs", 10));
        inventory.put("INV002", new InventoryItem("INV002", "Chicken Breast", 30, "kg", 5));
        inventory.put("INV003", new InventoryItem("INV003", "Shrimp", 15, "kg", 3));
        inventory.put("INV004", new InventoryItem("INV004", "Potatoes", 40, "kg", 8));
        inventory.put("INV005", new InventoryItem("INV005", "Coffee Beans", 12, "kg", 2));
        inventory.put("INV006", new InventoryItem("INV006", "Chocolate", 8, "kg", 2));

        saveAllData();
    }

    // Helper for seed list safety
    private static class MenuList extends ArrayList<MenuItem> {
        public void appendIfAbsent(MenuItem item) {
            this.add(item);
        }
    }

    // --- Authentication ---
    public User login(String usernameOrId, String password) {
        for (User u : users) {
            if ((u.getUserId().equalsIgnoreCase(usernameOrId) || u.getName().equalsIgnoreCase(usernameOrId) || u.getEmail().equalsIgnoreCase(usernameOrId))
                    && u.validatePassword(password)) {
                currentUser = u;
                return u;
            }
        }
        return null;
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public void logout() {
        currentUser = null;
    }

    // --- Staff Management (Admin) ---
    public List<User> getAllUsers() {
        return Collections.unmodifiableList(users);
    }

    public void addUser(User user) throws DuplicateRecordException {
        for (User u : users) {
            if (u.getUserId().equalsIgnoreCase(user.getUserId())) {
                throw new DuplicateRecordException("Staff member with ID " + user.getUserId() + " already exists.");
            }
        }
        users.add(user);
        saveAllData();
    }

    public void removeUser(String userId) {
        users.removeIf(u -> u.getUserId().equalsIgnoreCase(userId));
        saveAllData();
    }

    // --- Menu Management ---
    public List<MenuItem> getMenuItems() {
        return Collections.unmodifiableList(menuItems);
    }

    public void addMenuItem(MenuItem item) throws DuplicateRecordException {
        for (MenuItem m : menuItems) {
            if (m.getItemId().equalsIgnoreCase(item.getItemId())) {
                throw new DuplicateRecordException("Menu item with ID " + item.getItemId() + " already exists.");
            }
        }
        menuItems.add(item);
        saveAllData();
    }

    public void updateMenuItemPrice(String itemId, double newPrice) {
        for (MenuItem m : menuItems) {
            if (m.getItemId().equalsIgnoreCase(itemId)) {
                m.setPrice(newPrice);
                saveAllData();
                return;
            }
        }
    }

    public void setMenuItemAvailability(String itemId, boolean status) {
        for (MenuItem m : menuItems) {
            if (m.getItemId().equalsIgnoreCase(itemId)) {
                m.setAvailable(status);
                saveAllData();
                return;
            }
        }
    }

    public void removeMenuItem(String itemId) {
        menuItems.removeIf(m -> m.getItemId().equalsIgnoreCase(itemId));
        saveAllData();
    }

    // --- Table & Reservation Management ---
    public List<RestaurantTable> getTables() {
        return Collections.unmodifiableList(tables);
    }

    public RestaurantTable getTableById(String tableId) {
        for (RestaurantTable t : tables) {
            if (t.getTableId().equalsIgnoreCase(tableId)) {
                return t;
            }
        }
        return null;
    }

    public void reserveTable(String tableId, String customerName, String customerPhone, LocalDateTime dateTime) throws TableNotAvailableException {
        RestaurantTable table = getTableById(tableId);
        if (table == null) {
            throw new IllegalArgumentException("Table not found: " + tableId);
        }
        if (table.getStatus() != RestaurantTable.TableStatus.FREE) {
            throw new TableNotAvailableException("Table " + table.getTableNumber() + " is currently " + table.getStatus() + ".");
        }
        table.reserveTable();
        String resId = "RES" + (reservations.size() + 101);
        reservations.add(new Reservation(resId, customerName, customerPhone, dateTime, tableId));
        saveAllData();
    }

    public void freeTable(String tableId) {
        RestaurantTable table = getTableById(tableId);
        if (table != null) {
            table.freeTable();
            saveAllData();
        }
    }

    // --- Order Management ---
    public List<Order> getAllOrders() {
        return Collections.unmodifiableList(orders);
    }

    public Order createOrder(String tableId, String waiterId, List<OrderItem> orderItems) throws TableNotAvailableException, ItemNotAvailableException, InvalidOrderException {
        RestaurantTable table = getTableById(tableId);
        if (table == null) {
            throw new IllegalArgumentException("Table not found: " + tableId);
        }
        if (table.getStatus() == RestaurantTable.TableStatus.OCCUPIED) {
            // Check if there is an existing active order for this table
            boolean hasActive = false;
            for (Order o : orders) {
                if (o.getTableId().equalsIgnoreCase(tableId) && o.getStatus() != Order.OrderStatus.BILLED && o.getStatus() != Order.OrderStatus.CANCELLED) {
                    hasActive = true;
                    break;
                }
            }
            if (hasActive) {
                throw new TableNotAvailableException("Table " + table.getTableNumber() + " is already occupied with an active order.");
            }
        }

        if (orderItems == null || orderItems.isEmpty()) {
            throw new InvalidOrderException("Cannot place an order with no items.");
        }

        for (OrderItem oi : orderItems) {
            if (!oi.getMenuItem().isAvailable()) {
                throw new ItemNotAvailableException("Item " + oi.getMenuItem().getName() + " is currently unavailable.");
            }
        }

        String orderId = "ORD" + (orders.size() + 1001);
        Order newOrder = new Order(orderId, tableId, waiterId);
        for (OrderItem oi : orderItems) {
            newOrder.addItem(oi.getMenuItem(), oi.getQuantity());
        }

        table.occupyTable();
        orders.add(newOrder);
        saveAllData();
        return newOrder;
    }

    public void updateOrderStatus(String orderId, Order.OrderStatus status) {
        for (Order o : orders) {
            if (o.getOrderId().equalsIgnoreCase(orderId)) {
                o.setStatus(status);
                if (status == Order.OrderStatus.SERVED) {
                    // deduct estimated stock automatically
                    deductStockForOrder(o);
                }
                saveAllData();
                return;
            }
        }
    }

    public List<Order> getKitchenQueue() {
        return orders.stream()
                .filter(o -> o.getStatus() == Order.OrderStatus.PLACED || o.getStatus() == Order.OrderStatus.PREPARING)
                .collect(Collectors.toList());
    }

    // --- Billing & Payment ---
    public List<Bill> getBills() {
        return Collections.unmodifiableList(bills);
    }

    public Bill generateBill(String orderId, double taxRate, double discountAmount) throws InvalidOrderException {
        Order targetOrder = null;
        for (Order o : orders) {
            if (o.getOrderId().equalsIgnoreCase(orderId)) {
                targetOrder = o;
                break;
            }
        }
        if (targetOrder == null) {
            throw new InvalidOrderException("Order " + orderId + " not found.");
        }

        Bill bill = new Bill("BILL" + (bills.size() + 5001), targetOrder, taxRate, discountAmount);
        bills.add(bill);
        saveAllData();
        return bill;
    }

    public boolean processBillPayment(String billId, Payable paymentMethod) {
        for (Bill b : bills) {
            if (b.getBillId().equalsIgnoreCase(billId)) {
                boolean result = b.processPayment(paymentMethod);
                if (result) {
                    freeTable(b.getOrder().getTableId());
                    saveAllData();
                }
                return result;
            }
        }
        return false;
    }

    // --- Inventory Management ---
    public Map<String, InventoryItem> getInventoryMap() {
        return Collections.unmodifiableMap(inventory);
    }

    public void addOrUpdateInventoryItem(InventoryItem item) {
        inventory.put(item.getItemId(), item);
        saveAllData();
    }

    public void updateStock(String itemId, double changeAmount) {
        InventoryItem item = inventory.get(itemId);
        if (item != null) {
            item.updateStock(changeAmount);
            saveAllData();
        }
    }

    private void deductStockForOrder(Order order) {
        for (OrderItem oi : order.getItems()) {
            String name = oi.getMenuItem().getName();
            for (InventoryItem inv : inventory.values()) {
                if (inv.getName().toLowerCase().contains(name.toLowerCase()) || name.toLowerCase().contains(inv.getName().toLowerCase())) {
                    try {
                        inv.updateStock(-1.0 * oi.getQuantity());
                    } catch (Exception ignored) {}
                }
            }
        }
    }

    // --- Reporting ---
    public String generateSalesReport() {
        List<Bill> paidBills = bills.stream()
                .filter(b -> b.getPaymentStatus() == Bill.PaymentStatus.PAID)
                .collect(Collectors.toList());
        Reportable report = new SalesReport(paidBills);
        return report.generateReport();
    }

    public String generateInventoryReport() {
        Reportable report = new InventoryReport(inventory.values());
        return report.generateReport();
    }
}
