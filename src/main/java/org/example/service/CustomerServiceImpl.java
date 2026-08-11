package org.example.service;

import org.example.exception.ValidationException;
import org.example.model.Customer;
import org.example.repository.CustomerRepository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public class CustomerServiceImpl implements CustomerService {

    private final CustomerRepository customerRepository;

    public CustomerServiceImpl(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    @Override
    public Customer createCustomer(Customer customer) {
        if (customer == null) {
            throw new ValidationException("Customer cannot be null.");
        }
        if (customer.getCustomerId() <= 0) {
            throw new ValidationException("Customer ID must be a positive number.");
        }
        if (customerRepository.existsById(customer.getCustomerId())) {
            throw new ValidationException("Customer ID " + customer.getCustomerId() + " already exists.");
        }
        if (customer.getEmail() == null || customer.getEmail().trim().isEmpty()) {
            throw new ValidationException("Email address cannot be empty.");
        }
        if (customerRepository.existsByEmail(customer.getEmail().trim())) {
            throw new ValidationException("Email address " + customer.getEmail() + " is already registered.");
        }
        if (customer.getPassword() == null || customer.getPassword().trim().isEmpty()) {
            throw new ValidationException("Password cannot be empty.");
        }
        if (customer.getCredit() == null || customer.getCredit().compareTo(BigDecimal.ZERO) < 0) {
            throw new ValidationException("Customer credit cannot be negative.");
        }

        customer.setEmail(customer.getEmail().trim());
        return customerRepository.save(customer);
    }

    @Override
    public Optional<Customer> getCustomerById(long customerId) {
        return customerRepository.findById(customerId);
    }

    @Override
    public Optional<Customer> login(String email, String password) {
        if (email == null || email.trim().isEmpty() || password == null || password.trim().isEmpty()) {
            return Optional.empty();
        }
        return customerRepository.findByEmailAndPassword(email.trim(), password.trim());
    }

    @Override
    public List<Customer> getAllCustomers() {
        return customerRepository.findAll();
    }
}
