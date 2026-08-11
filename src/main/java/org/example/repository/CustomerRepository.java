package org.example.repository;

import org.example.model.Customer;

import java.math.BigDecimal;
import java.sql.Connection;
import java.util.List;
import java.util.Optional;

public interface CustomerRepository {
    Customer save(Customer customer);
    Optional<Customer> findById(long customerId);
    Optional<Customer> findByEmail(String email);
    Optional<Customer> findByEmailAndPassword(String email, String password);
    List<Customer> findAll();
    boolean updateCredit(Connection conn, long customerId, BigDecimal newCredit);
    boolean existsById(long customerId);
    boolean existsByEmail(String email);
}
