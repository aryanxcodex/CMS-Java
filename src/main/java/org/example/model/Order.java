package org.example.model;

import java.time.LocalDate;
import java.util.Objects;

public class Order {
    private long orderNo;
    private LocalDate orderDate;
    private long customerId;
    private String productNo;
    private int quantity;

    public Order() {
    }

    public Order(long orderNo, LocalDate orderDate, long customerId, String productNo, int quantity) {
        this.orderNo = orderNo;
        this.orderDate = orderDate;
        this.customerId = customerId;
        this.productNo = productNo;
        this.quantity = quantity;
    }

    public long getOrderNo() {
        return orderNo;
    }

    public void setOrderNo(long orderNo) {
        this.orderNo = orderNo;
    }

    public LocalDate getOrderDate() {
        return orderDate;
    }

    public void setOrderDate(LocalDate orderDate) {
        this.orderDate = orderDate;
    }

    public long getCustomerId() {
        return customerId;
    }

    public void setCustomerId(long customerId) {
        this.customerId = customerId;
    }

    public String getProductNo() {
        return productNo;
    }

    public void setProductNo(String productNo) {
        this.productNo = productNo;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Order order = (Order) o;
        return orderNo == order.orderNo;
    }

    @Override
    public int hashCode() {
        return Objects.hash(orderNo);
    }

    @Override
    public String toString() {
        return "Order{" +
                "orderNo=" + orderNo +
                ", orderDate=" + orderDate +
                ", customerId=" + customerId +
                ", productNo='" + productNo + '\'' +
                ", quantity=" + quantity +
                '}';
    }
}
