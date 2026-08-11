package org.example;

import org.example.console.ConsoleUI;
import org.example.repository.*;
import org.example.service.*;
import org.example.util.DatabaseInitializer;

public class Main {
    public static void main(String[] args) {
        // Auto-initialize DB schema and default catalog if not already created
        try {
            DatabaseInitializer.initializeSchema();
            DatabaseInitializer.seedData();
        } catch (Exception e) {
            // Silently ignore if already initialized
        }

        CustomerRepository customerRepository = new CustomerRepositoryImpl();
        ProductRepository productRepository = new ProductRepositoryImpl();
        OrderRepository orderRepository = new OrderRepositoryImpl();

        CustomerService customerService = new CustomerServiceImpl(customerRepository);
        ProductService productService = new ProductServiceImpl(productRepository);
        OrderService orderService = new OrderServiceImpl(customerRepository, productRepository, orderRepository);

        ConsoleUI consoleUI = new ConsoleUI(customerService, productService, orderService);
        consoleUI.start();
    }
}