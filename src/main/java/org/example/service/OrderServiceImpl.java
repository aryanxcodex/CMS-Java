package org.example.service;

import org.example.dto.CustomerInvoice;
import org.example.exception.*;
import org.example.model.Customer;
import org.example.model.Order;
import org.example.model.OrderDetail;
import org.example.model.Product;
import org.example.repository.CustomerRepository;
import org.example.repository.OrderRepository;
import org.example.repository.ProductRepository;
import org.example.util.DatabaseConnectionUtil;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class OrderServiceImpl implements OrderService {

    private final CustomerRepository customerRepository;
    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;

    public OrderServiceImpl(CustomerRepository customerRepository,
                            ProductRepository productRepository,
                            OrderRepository orderRepository) {
        this.customerRepository = customerRepository;
        this.productRepository = productRepository;
        this.orderRepository = orderRepository;
    }

    @Override
    public Order placeOrder(long customerId, String productNo, int quantity) {
        // Validation 3 — Quantity
        if (quantity <= 0) {
            throw new ValidationException("Order quantity must be greater than zero.");
        }

        // Validation 1 — Customer
        Optional<Customer> customerOpt = customerRepository.findById(customerId);
        if (!customerOpt.isPresent()) {
            throw new EntityNotFoundException("Customer with ID " + customerId + " does not exist.");
        }
        Customer customer = customerOpt.get();

        // Validation 2 — Product
        if (productNo == null || productNo.trim().isEmpty()) {
            throw new ValidationException("Product number cannot be empty.");
        }
        Optional<Product> productOpt = productRepository.findByProductNo(productNo.trim());
        if (!productOpt.isPresent()) {
            throw new EntityNotFoundException("Product with number '" + productNo + "' does not exist.");
        }
        Product product = productOpt.get();

        // Validation 4 — Stock
        if (product.getStock() < quantity) {
            throw new InsufficientStockException("Insufficient product stock. Available: " +
                    product.getStock() + ", Requested: " + quantity);
        }

        // Validation 5 — Order Amount
        BigDecimal orderAmount = product.getPrice().multiply(BigDecimal.valueOf(quantity));

        // Validation 6 — Customer Credit
        if (customer.getCredit().compareTo(orderAmount) < 0) {
            throw new InsufficientCreditException("Insufficient customer credit. Available: ₹" +
                    customer.getCredit() + ", Required: ₹" + orderAmount);
        }

        // Transaction Execution: Atomic stock update, credit update, order creation
        Connection conn = null;
        try {
            conn = DatabaseConnectionUtil.getConnection();
            conn.setAutoCommit(false);

            // 1. Deduct Product Stock
            BigDecimal newCredit = customer.getCredit().subtract(orderAmount);
            int newStock = product.getStock() - quantity;

            boolean stockUpdated = productRepository.updateStock(conn, product.getProductNo(), newStock);
            if (!stockUpdated) {
                throw new BusinessException("Failed to update product stock during order placement.");
            }

            // 2. Deduct Customer Credit
            boolean creditUpdated = customerRepository.updateCredit(conn, customer.getCustomerId(), newCredit);
            if (!creditUpdated) {
                throw new BusinessException("Failed to update customer credit during order placement.");
            }

            // 3. Create Order
            Order newOrder = new Order(0, LocalDate.now(), customerId, product.getProductNo(), quantity);
            Order createdOrder = orderRepository.saveInTransaction(conn, newOrder);

            conn.commit();
            return createdOrder;
        } catch (Exception e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException rollbackEx) {
                    // Suppress rollback exception to throw original exception
                }
            }
            if (e instanceof BusinessException) {
                throw (BusinessException) e;
            }
            throw new BusinessException("Failed to process order due to database transaction error: " + e.getMessage(), e);
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException closeEx) {
                    // Ignore connection close exception
                }
            }
        }
    }

    @Override
    public List<Order> getCustomerOrderHistory(long customerId) {
        if (!customerRepository.existsById(customerId)) {
            throw new EntityNotFoundException("Customer with ID " + customerId + " does not exist.");
        }
        return orderRepository.findByCustomerId(customerId);
    }

    @Override
    public List<Order> getCustomerOrdersAfterDate(long customerId, LocalDate date) {
        if (!customerRepository.existsById(customerId)) {
            throw new EntityNotFoundException("Customer with ID " + customerId + " does not exist.");
        }
        if (date == null) {
            throw new ValidationException("Date filter cannot be null.");
        }
        return orderRepository.findByCustomerIdAndDateAfter(customerId, date);
    }

    @Override
    public List<Order> getCustomerOrdersBeforeDate(long customerId, LocalDate date) {
        if (!customerRepository.existsById(customerId)) {
            throw new EntityNotFoundException("Customer with ID " + customerId + " does not exist.");
        }
        if (date == null) {
            throw new ValidationException("Date filter cannot be null.");
        }
        return orderRepository.findByCustomerIdAndDateBefore(customerId, date);
    }

    @Override
    public List<Order> getCustomerOrdersInDateRange(long customerId, LocalDate startDate, LocalDate endDate) {
        if (!customerRepository.existsById(customerId)) {
            throw new EntityNotFoundException("Customer with ID " + customerId + " does not exist.");
        }
        if (startDate == null || endDate == null) {
            throw new ValidationException("Start date and end date cannot be null.");
        }
        if (startDate.isAfter(endDate)) {
            throw new ValidationException("Start date cannot be after end date.");
        }
        return orderRepository.findByCustomerIdAndDateRange(customerId, startDate, endDate);
    }

    @Override
    public CustomerInvoice generateCustomerInvoice(long customerId) {
        Optional<Customer> customerOpt = customerRepository.findById(customerId);
        if (!customerOpt.isPresent()) {
            throw new EntityNotFoundException("Customer with ID " + customerId + " does not exist.");
        }
        Customer customer = customerOpt.get();
        List<OrderDetail> details = orderRepository.findOrderDetailsByCustomerId(customerId);
        return new CustomerInvoice(customer.getCustomerId(), customer.getEmail(), details);
    }

    @Override
    public List<OrderDetail> getOrderDetailsByCustomer(long customerId) {
        if (!customerRepository.existsById(customerId)) {
            throw new EntityNotFoundException("Customer with ID " + customerId + " does not exist.");
        }
        return orderRepository.findOrderDetailsByCustomerId(customerId);
    }
}
