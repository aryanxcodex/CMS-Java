package org.example.repository;

import org.example.model.Order;
import org.example.model.OrderDetail;

import java.sql.Connection;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface OrderRepository {
    Order saveInTransaction(Connection conn, Order order);
    Optional<Order> findById(long orderNo);
    List<Order> findAll();
    List<Order> findByCustomerId(long customerId);
    List<Order> findByCustomerIdAndDateAfter(long customerId, LocalDate date);
    List<Order> findByCustomerIdAndDateBefore(long customerId, LocalDate date);
    List<Order> findByCustomerIdAndDateRange(long customerId, LocalDate startDate, LocalDate endDate);
    List<Order> findByDateRange(LocalDate startDate, LocalDate endDate);
    List<OrderDetail> findOrderDetailsByCustomerId(long customerId);
    List<OrderDetail> findAllOrderDetails();
}
