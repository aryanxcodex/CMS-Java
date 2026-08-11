package org.example.dto;

import java.math.BigDecimal;

public class CustomerPurchase {
    private final long customerId;
    private final String customerEmail;
    private final BigDecimal totalPurchase;

    public CustomerPurchase(long customerId, String customerEmail, BigDecimal totalPurchase) {
        this.customerId = customerId;
        this.customerEmail = customerEmail;
        this.totalPurchase = totalPurchase;
    }

    public long getCustomerId() {
        return customerId;
    }

    public String getCustomerEmail() {
        return customerEmail;
    }

    public BigDecimal getTotalPurchase() {
        return totalPurchase;
    }
}
