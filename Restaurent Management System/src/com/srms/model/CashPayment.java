package com.srms.model;

public class CashPayment implements Payable {
    private static final long serialVersionUID = 1L;

    private double cashTendered;
    private double changeDue;

    public CashPayment(double cashTendered) {
        this.cashTendered = cashTendered;
    }

    public double getCashTendered() {
        return cashTendered;
    }

    public double getChangeDue() {
        return changeDue;
    }

    @Override
    public boolean processPayment(double amount) {
        if (cashTendered >= amount) {
            this.changeDue = cashTendered - amount;
            return true;
        }
        return false;
    }

    @Override
    public String getPaymentMethodName() {
        return "Cash Payment";
    }
}
