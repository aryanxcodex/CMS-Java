package org.example;

import org.example.console.ConsoleUI;
import org.example.repository.*;
import org.example.service.*;

public class Main {
    public static void main(String[] args) {
        CustomerRepository customerRepository = new CustomerRepositoryImpl();
        ProductRepository productRepository = new ProductRepositoryImpl();
        OrderRepository orderRepository = new OrderRepositoryImpl();
        AnalysisRepository analysisRepository = new AnalysisRepositoryImpl();

        CustomerService customerService = new CustomerServiceImpl(customerRepository);
        ProductService productService = new ProductServiceImpl(productRepository);
        OrderService orderService = new OrderServiceImpl(customerRepository, productRepository, orderRepository);
        AnalysisService analysisService = new AnalysisServiceImpl(analysisRepository);

        ConsoleUI consoleUI = new ConsoleUI(customerService, productService, orderService, analysisService);
        consoleUI.start();
    }
}
