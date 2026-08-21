package com.srms.model;

public class Admin extends User {
    private static final long serialVersionUID = 1L;
    private String employeeId;

    public Admin(String userId, String name, String email, String password, String employeeId) {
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
        return "Admin";
    }

    @Override
    public void showDashboard() {
        System.out.println("Displaying Admin Dashboard for " + getName());
    }
}
