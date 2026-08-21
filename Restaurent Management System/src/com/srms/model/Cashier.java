package com.srms.model;

public class Cashier extends User {
    private static final long serialVersionUID = 1L;
    private String employeeId;

    public Cashier(String userId, String name, String email, String password, String employeeId) {
        super(userId, name, email, password);
        this.employeeId = employeeId;
    }

    public String getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(String employeeId) {
        this.employeeId = employeeId;
    }

    @Override
    public String getRole() {
        return "Cashier";
    }

    @Override
    public void showDashboard() {
        System.out.println("Displaying Cashier Dashboard for " + getName());
    }
}
