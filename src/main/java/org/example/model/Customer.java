package org.example.model;

import java.math.BigDecimal;
import java.util.Objects;

public class Customer {
    private long customerId;
    private String password;
    private String email;
    private BigDecimal credit;

    public Customer() {
    }

    public Customer(String password, String email, BigDecimal credit) {
        this.password = password;
        this.email = email;
        this.credit = credit;
    }

    public Customer(long customerId, String password, String email, BigDecimal credit) {
        this.customerId = customerId;
        this.password = password;
        this.email = email;
        this.credit = credit;
    }

    public long getCustomerId() {
        return customerId;
    }

    public void setCustomerId(long customerId) {
        this.customerId = customerId;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public BigDecimal getCredit() {
        return credit;
    }

    public void setCredit(BigDecimal credit) {
        this.credit = credit;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Customer customer = (Customer) o;
        return customerId == customer.customerId;
    }

    @Override
    public int hashCode() {
        return Objects.hash(customerId);
    }

    @Override
    public String toString() {
        return "Customer{" +
                "customerId=" + customerId +
                ", email='" + email + '\'' +
                ", credit=" + credit +
                '}';
    }
}
