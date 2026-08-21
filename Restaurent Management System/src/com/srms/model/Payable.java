package com.srms.model;

import java.io.Serializable;

public interface Payable extends Serializable {
    boolean processPayment(double amount);
    String getPaymentMethodName();
}
