package org.example.repository;

import org.example.exception.BusinessException;
import org.example.model.Customer;
import org.example.util.DatabaseConnectionUtil;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class CustomerRepositoryImpl implements CustomerRepository {

    @Override
    public Customer save(Customer customer) {
        String sql = "INSERT INTO customers (password, email, credit) VALUES (?, ?, ?) RETURNING customer_id";
        try (Connection conn = DatabaseConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, customer.getPassword());
            ps.setString(2, customer.getEmail());
            ps.setBigDecimal(3, customer.getCredit());
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new SQLException("Database did not return a customer ID.");
                }
                customer.setCustomerId(rs.getLong("customer_id"));
            }
            return customer;
        } catch (SQLException e) {
            throw new BusinessException("Database error saving customer: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Customer> findById(long customerId) {
        String sql = "SELECT customer_id, password, email, credit FROM customers WHERE customer_id = ?";
        try (Connection conn = DatabaseConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, customerId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToCustomer(rs));
                }
            }
        } catch (SQLException e) {
            throw new BusinessException("Database error searching customer by ID: " + e.getMessage(), e);
        }
        return Optional.empty();
    }

    @Override
    public Optional<Customer> findByEmail(String email) {
        String sql = "SELECT customer_id, password, email, credit FROM customers WHERE email = ?";
        try (Connection conn = DatabaseConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToCustomer(rs));
                }
            }
        } catch (SQLException e) {
            throw new BusinessException("Database error searching customer by email: " + e.getMessage(), e);
        }
        return Optional.empty();
    }

    @Override
    public Optional<Customer> findByEmailAndPassword(String email, String password) {
        String sql = "SELECT customer_id, password, email, credit FROM customers WHERE email = ? AND password = ?";
        try (Connection conn = DatabaseConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            ps.setString(2, password);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToCustomer(rs));
                }
            }
        } catch (SQLException e) {
            throw new BusinessException("Database error searching customer by credentials: " + e.getMessage(), e);
        }
        return Optional.empty();
    }

    @Override
    public List<Customer> findAll() {
        String sql = "SELECT customer_id, password, email, credit FROM customers ORDER BY customer_id";
        List<Customer> customers = new ArrayList<>();
        try (Connection conn = DatabaseConnectionUtil.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                customers.add(mapResultSetToCustomer(rs));
            }
        } catch (SQLException e) {
            throw new BusinessException("Database error fetching all customers: " + e.getMessage(), e);
        }
        return customers;
    }

    @Override
    public boolean updateCredit(Connection conn, long customerId, BigDecimal newCredit) {
        String sql = "UPDATE customers SET credit = ? WHERE customer_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBigDecimal(1, newCredit);
            ps.setLong(2, customerId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new BusinessException("Database error updating customer credit: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean existsById(long customerId) {
        String sql = "SELECT 1 FROM customers WHERE customer_id = ?";
        try (Connection conn = DatabaseConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, customerId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new BusinessException("Database error checking customer existence: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean existsByEmail(String email) {
        String sql = "SELECT 1 FROM customers WHERE email = ?";
        try (Connection conn = DatabaseConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new BusinessException("Database error checking email existence: " + e.getMessage(), e);
        }
    }

    private Customer mapResultSetToCustomer(ResultSet rs) throws SQLException {
        return new Customer(
                rs.getLong("customer_id"),
                rs.getString("password"),
                rs.getString("email"),
                rs.getBigDecimal("credit")
        );
    }
}
