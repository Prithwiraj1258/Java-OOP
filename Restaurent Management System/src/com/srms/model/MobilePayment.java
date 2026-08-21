package com.srms.model;

public class MobilePayment implements Payable {
    private static final long serialVersionUID = 1L;

    private String providerName; // e.g. bKash, Nagad, ApplePay
    private String mobileNumber;
    private String transactionRef;

    public MobilePayment(String providerName, String mobileNumber, String transactionRef) {
        this.providerName = providerName;
        this.mobileNumber = mobileNumber;
        this.transactionRef = transactionRef;
    }

    @Override
    public boolean processPayment(double amount) {
        return amount > 0 && transactionRef != null && !transactionRef.trim().isEmpty();
    }

    @Override
    public String getPaymentMethodName() {
        return "Mobile Payment (" + providerName + ": " + mobileNumber + ")";
    }
}
