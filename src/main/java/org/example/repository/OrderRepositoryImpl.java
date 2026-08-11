package org.example.repository;

import org.example.exception.BusinessException;
import org.example.model.Order;
import org.example.model.OrderDetail;
import org.example.util.DatabaseConnectionUtil;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class OrderRepositoryImpl implements OrderRepository {

    @Override
    public Order saveInTransaction(Connection conn, Order order) {
        String sql = "INSERT INTO orders (order_date, customer_id, product_no, quantity) VALUES (?, ?, ?, ?) RETURNING order_no";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(order.getOrderDate()));
            ps.setLong(2, order.getCustomerId());
            ps.setString(3, order.getProductNo());
            ps.setInt(4, order.getQuantity());

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    long generatedOrderNo = rs.getLong(1);
                    order.setOrderNo(generatedOrderNo);
                }
            }
            return order;
        } catch (SQLException e) {
            throw new BusinessException("Database error saving order in transaction: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Order> findById(long orderNo) {
        String sql = "SELECT order_no, order_date, customer_id, product_no, quantity FROM orders WHERE order_no = ?";
        try (Connection conn = DatabaseConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, orderNo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToOrder(rs));
                }
            }
        } catch (SQLException e) {
            throw new BusinessException("Database error fetching order by ID: " + e.getMessage(), e);
        }
        return Optional.empty();
    }

    @Override
    public List<Order> findAll() {
        String sql = "SELECT order_no, order_date, customer_id, product_no, quantity FROM orders ORDER BY order_no ASC";
        List<Order> orders = new ArrayList<>();
        try (Connection conn = DatabaseConnectionUtil.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                orders.add(mapResultSetToOrder(rs));
            }
        } catch (SQLException e) {
            throw new BusinessException("Database error fetching all orders: " + e.getMessage(), e);
        }
        return orders;
    }

    @Override
    public List<Order> findByCustomerId(long customerId) {
        String sql = "SELECT order_no, order_date, customer_id, product_no, quantity FROM orders WHERE customer_id = ? ORDER BY order_no ASC";
        List<Order> orders = new ArrayList<>();
        try (Connection conn = DatabaseConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, customerId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    orders.add(mapResultSetToOrder(rs));
                }
            }
        } catch (SQLException e) {
            throw new BusinessException("Database error fetching customer orders: " + e.getMessage(), e);
        }
        return orders;
    }

    @Override
    public List<Order> findByCustomerIdAndDateAfter(long customerId, LocalDate date) {
        String sql = "SELECT order_no, order_date, customer_id, product_no, quantity FROM orders WHERE customer_id = ? AND order_date > ? ORDER BY order_date ASC";
        List<Order> orders = new ArrayList<>();
        try (Connection conn = DatabaseConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, customerId);
            ps.setDate(2, Date.valueOf(date));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    orders.add(mapResultSetToOrder(rs));
                }
            }
        } catch (SQLException e) {
            throw new BusinessException("Database error fetching orders after date: " + e.getMessage(), e);
        }
        return orders;
    }

    @Override
    public List<Order> findByCustomerIdAndDateBefore(long customerId, LocalDate date) {
        String sql = "SELECT order_no, order_date, customer_id, product_no, quantity FROM orders WHERE customer_id = ? AND order_date < ? ORDER BY order_date ASC";
        List<Order> orders = new ArrayList<>();
        try (Connection conn = DatabaseConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, customerId);
            ps.setDate(2, Date.valueOf(date));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    orders.add(mapResultSetToOrder(rs));
                }
            }
        } catch (SQLException e) {
            throw new BusinessException("Database error fetching orders before date: " + e.getMessage(), e);
        }
        return orders;
    }

    @Override
    public List<Order> findByCustomerIdAndDateRange(long customerId, LocalDate startDate, LocalDate endDate) {
        String sql = "SELECT order_no, order_date, customer_id, product_no, quantity FROM orders WHERE customer_id = ? AND order_date >= ? AND order_date <= ? ORDER BY order_date ASC";
        List<Order> orders = new ArrayList<>();
        try (Connection conn = DatabaseConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, customerId);
            ps.setDate(2, Date.valueOf(startDate));
            ps.setDate(3, Date.valueOf(endDate));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    orders.add(mapResultSetToOrder(rs));
                }
            }
        } catch (SQLException e) {
            throw new BusinessException("Database error fetching orders in date range: " + e.getMessage(), e);
        }
        return orders;
    }

    @Override
    public List<Order> findByDateRange(LocalDate startDate, LocalDate endDate) {
        String sql = "SELECT order_no, order_date, customer_id, product_no, quantity FROM orders WHERE order_date >= ? AND order_date <= ? ORDER BY order_date ASC";
        List<Order> orders = new ArrayList<>();
        try (Connection conn = DatabaseConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(startDate));
            ps.setDate(2, Date.valueOf(endDate));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    orders.add(mapResultSetToOrder(rs));
                }
            }
        } catch (SQLException e) {
            throw new BusinessException("Database error fetching orders in date range: " + e.getMessage(), e);
        }
        return orders;
    }

    @Override
    public List<OrderDetail> findOrderDetailsByCustomerId(long customerId) {
        String sql = "SELECT o.order_no, o.order_date, o.customer_id, c.email AS customer_email, " +
                     "o.product_no, p.price AS product_price, o.quantity, " +
                     "(p.price * o.quantity) AS order_amount " +
                     "FROM orders o " +
                     "JOIN customers c ON o.customer_id = c.customer_id " +
                     "JOIN products p ON o.product_no = p.product_no " +
                     "WHERE o.customer_id = ? " +
                     "ORDER BY o.order_no ASC";
        List<OrderDetail> details = new ArrayList<>();
        try (Connection conn = DatabaseConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, customerId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    details.add(mapResultSetToOrderDetail(rs));
                }
            }
        } catch (SQLException e) {
            throw new BusinessException("Database error fetching order details by customer ID: " + e.getMessage(), e);
        }
        return details;
    }

    @Override
    public List<OrderDetail> findAllOrderDetails() {
        String sql = "SELECT o.order_no, o.order_date, o.customer_id, c.email AS customer_email, " +
                     "o.product_no, p.price AS product_price, o.quantity, " +
                     "(p.price * o.quantity) AS order_amount " +
                     "FROM orders o " +
                     "JOIN customers c ON o.customer_id = c.customer_id " +
                     "JOIN products p ON o.product_no = p.product_no " +
                     "ORDER BY o.order_no ASC";
        List<OrderDetail> details = new ArrayList<>();
        try (Connection conn = DatabaseConnectionUtil.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                details.add(mapResultSetToOrderDetail(rs));
            }
        } catch (SQLException e) {
            throw new BusinessException("Database error fetching all order details: " + e.getMessage(), e);
        }
        return details;
    }

    private Order mapResultSetToOrder(ResultSet rs) throws SQLException {
        return new Order(
                rs.getLong("order_no"),
                rs.getDate("order_date").toLocalDate(),
                rs.getLong("customer_id"),
                rs.getString("product_no"),
                rs.getInt("quantity")
        );
    }

    private OrderDetail mapResultSetToOrderDetail(ResultSet rs) throws SQLException {
        return new OrderDetail(
                rs.getLong("order_no"),
                rs.getDate("order_date").toLocalDate(),
                rs.getLong("customer_id"),
                rs.getString("customer_email"),
                rs.getString("product_no"),
                rs.getBigDecimal("product_price"),
                rs.getInt("quantity"),
                rs.getBigDecimal("order_amount")
        );
    }
}
