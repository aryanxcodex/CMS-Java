package org.example.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

public class OrderDetail {
    private long orderNo;
    private LocalDate orderDate;
    private long customerId;
    private String customerEmail;
    private String productNo;
    private BigDecimal productPrice;
    private int quantity;
    private BigDecimal orderAmount;

    public OrderDetail() {
    }

    public OrderDetail(long orderNo, LocalDate orderDate, long customerId, String customerEmail,
                       String productNo, BigDecimal productPrice, int quantity) {
        this.orderNo = orderNo;
        this.orderDate = orderDate;
        this.customerId = customerId;
        this.customerEmail = customerEmail;
        this.productNo = productNo;
        this.productPrice = productPrice;
        this.quantity = quantity;
        this.orderAmount = productPrice != null ? productPrice.multiply(BigDecimal.valueOf(quantity)) : BigDecimal.ZERO;
    }

    public OrderDetail(long orderNo, LocalDate orderDate, long customerId, String customerEmail,
                       String productNo, BigDecimal productPrice, int quantity, BigDecimal orderAmount) {
        this.orderNo = orderNo;
        this.orderDate = orderDate;
        this.customerId = customerId;
        this.customerEmail = customerEmail;
        this.productNo = productNo;
        this.productPrice = productPrice;
        this.quantity = quantity;
        this.orderAmount = orderAmount;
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

    public String getCustomerEmail() {
        return customerEmail;
    }

    public void setCustomerEmail(String customerEmail) {
        this.customerEmail = customerEmail;
    }

    public String getProductNo() {
        return productNo;
    }

    public void setProductNo(String productNo) {
        this.productNo = productNo;
    }

    public BigDecimal getProductPrice() {
        return productPrice;
    }

    public void setProductPrice(BigDecimal productPrice) {
        this.productPrice = productPrice;
        if (productPrice != null && this.quantity > 0) {
            this.orderAmount = productPrice.multiply(BigDecimal.valueOf(this.quantity));
        }
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
        if (this.productPrice != null) {
            this.orderAmount = this.productPrice.multiply(BigDecimal.valueOf(quantity));
        }
    }

    public BigDecimal getOrderAmount() {
        return orderAmount;
    }

    public void setOrderAmount(BigDecimal orderAmount) {
        this.orderAmount = orderAmount;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        OrderDetail that = (OrderDetail) o;
        return orderNo == that.orderNo;
    }

    @Override
    public int hashCode() {
        return Objects.hash(orderNo);
    }

    @Override
    public String toString() {
        return "OrderDetail{" +
                "orderNo=" + orderNo +
                ", orderDate=" + orderDate +
                ", customerId=" + customerId +
                ", productNo='" + productNo + '\'' +
                ", productPrice=" + productPrice +
                ", quantity=" + quantity +
                ", orderAmount=" + orderAmount +
                '}';
    }
}
