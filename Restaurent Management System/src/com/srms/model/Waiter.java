package com.srms.model;

public class Waiter extends User {
    private static final long serialVersionUID = 1L;
    private String employeeId;

    public Waiter(String userId, String name, String email, String password, String employeeId) {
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
        return "Waiter";
    }

    @Override
    public void showDashboard() {
        System.out.println("Displaying Waiter Dashboard for " + getName());
    }
}
