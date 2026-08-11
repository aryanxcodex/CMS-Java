package org.example.service;

import org.example.dto.CustomerInvoice;
import org.example.model.Order;
import org.example.model.OrderDetail;

import java.time.LocalDate;
import java.util.List;

public interface OrderService {
    Order placeOrder(long customerId, String productNo, int quantity);
    List<Order> getCustomerOrderHistory(long customerId);
    List<Order> getCustomerOrdersAfterDate(long customerId, LocalDate date);
    List<Order> getCustomerOrdersBeforeDate(long customerId, LocalDate date);
    List<Order> getCustomerOrdersInDateRange(long customerId, LocalDate startDate, LocalDate endDate);
    CustomerInvoice generateCustomerInvoice(long customerId);
    List<OrderDetail> getOrderDetailsByCustomer(long customerId);
}
