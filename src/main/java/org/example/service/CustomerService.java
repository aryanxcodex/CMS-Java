package org.example.service;

import org.example.model.Customer;

import java.util.List;
import java.util.Optional;

public interface CustomerService {
    Customer createCustomer(Customer customer);
    Optional<Customer> getCustomerById(long customerId);
    Optional<Customer> login(String email, String password);
    List<Customer> getAllCustomers();
}
