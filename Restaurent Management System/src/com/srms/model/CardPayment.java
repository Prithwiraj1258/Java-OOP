package com.srms.model;

public class CardPayment implements Payable {
    private static final long serialVersionUID = 1L;

    private String cardNumberLastFour;
    private String transactionId;

    public CardPayment(String cardNumberLastFour, String transactionId) {
        this.cardNumberLastFour = cardNumberLastFour;
        this.transactionId = transactionId;
    }

    public String getCardNumberLastFour() {
        return cardNumberLastFour;
    }

    public String getTransactionId() {
        return transactionId;
    }

    @Override
    public boolean processPayment(double amount) {
        // Simulated payment gateway verification
        return amount > 0 && cardNumberLastFour != null && cardNumberLastFour.length() == 4;
    }

    @Override
    public String getPaymentMethodName() {
        return "Card Payment (Ending " + cardNumberLastFour + ")";
    }
}
