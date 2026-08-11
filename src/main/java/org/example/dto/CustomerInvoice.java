package org.example.dto;

import org.example.model.OrderDetail;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class CustomerInvoice {
    private long customerId;
    private String customerEmail;
    private List<OrderDetail> orderDetails;
    private BigDecimal totalInvoiceAmount;
    private OrderDetail highestValueOrder;
    private OrderDetail lowestValueOrder;
    private int numberOfOrders;

    public CustomerInvoice() {
        this.orderDetails = Collections.emptyList();
        this.totalInvoiceAmount = BigDecimal.ZERO;
    }

    public CustomerInvoice(long customerId, String customerEmail, List<OrderDetail> orderDetails) {
        this.customerId = customerId;
        this.customerEmail = customerEmail;
        this.orderDetails = orderDetails != null ? orderDetails : Collections.emptyList();
        calculateInvoiceStatistics();
    }

    private void calculateInvoiceStatistics() {
        this.numberOfOrders = this.orderDetails.size();
        if (this.orderDetails.isEmpty()) {
            this.totalInvoiceAmount = BigDecimal.ZERO;
            this.highestValueOrder = null;
            this.lowestValueOrder = null;
            return;
        }

        this.totalInvoiceAmount = this.orderDetails.stream()
                .map(OrderDetail::getOrderAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        this.highestValueOrder = this.orderDetails.stream()
                .max(Comparator.comparing(OrderDetail::getOrderAmount))
                .orElse(null);

        this.lowestValueOrder = this.orderDetails.stream()
                .min(Comparator.comparing(OrderDetail::getOrderAmount))
                .orElse(null);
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

    public List<OrderDetail> getOrderDetails() {
        return orderDetails;
    }

    public void setOrderDetails(List<OrderDetail> orderDetails) {
        this.orderDetails = orderDetails;
        calculateInvoiceStatistics();
    }

    public BigDecimal getTotalInvoiceAmount() {
        return totalInvoiceAmount;
    }

    public OrderDetail getHighestValueOrder() {
        return highestValueOrder;
    }

    public OrderDetail getLowestValueOrder() {
        return lowestValueOrder;
    }

    public int getNumberOfOrders() {
        return numberOfOrders;
    }
}
