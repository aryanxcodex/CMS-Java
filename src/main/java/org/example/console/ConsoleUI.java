package org.example.console;

import org.example.dto.CustomerInvoice;
import org.example.dto.CustomerPurchase;
import org.example.dto.MonthlySales;
import org.example.dto.ProductRevenue;
import org.example.dto.ProductSales;
import org.example.exception.BusinessException;
import org.example.model.Customer;
import org.example.model.Order;
import org.example.model.OrderDetail;
import org.example.model.Product;
import org.example.service.CustomerService;
import org.example.service.AnalysisService;
import org.example.service.OrderService;
import org.example.service.ProductService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

public class ConsoleUI {

    private final CustomerService customerService;
    private final ProductService productService;
    private final OrderService orderService;
    private final AnalysisService analysisService;
    private final Scanner scanner;
    private final DateTimeFormatter dateFormatter;

    public ConsoleUI(CustomerService customerService,
                     ProductService productService,
                     OrderService orderService,
                     AnalysisService analysisService) {
        this.customerService = customerService;
        this.productService = productService;
        this.orderService = orderService;
        this.analysisService = analysisService;
        this.scanner = new Scanner(System.in);
        this.dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    }

    public void start() {
        System.out.println("==========================================================");
        System.out.println("   WELCOME TO CUSTOMER ORDER & INVOICE MANAGEMENT SYSTEM  ");
        System.out.println("==========================================================");

        boolean running = true;
        while (running) {
            System.out.println("\n---------------- MAIN MENU ----------------");
            System.out.println("1. Customer Login");
            System.out.println("2. Register New Customer");
            System.out.println("3. Product Management (Admin/Catalog)");
            System.out.println("4. Sales Analysis (Admin)");
            System.out.println("5. Exit");
            System.out.print("Enter choice (1-5): ");

            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1":
                    handleCustomerLogin();
                    break;
                case "2":
                    handleRegisterCustomer();
                    break;
                case "3":
                    handleProductManagementMenu();
                    break;
                case "4":
                    handleAnalysisMenu();
                    break;
                case "5":
                    running = false;
                    System.out.println("\nThank you for using Customer Order & Invoice Management System. Goodbye!");
                    break;
                default:
                    System.out.println("[ERROR] Invalid selection. Please enter a number from 1 to 5.");
            }
        }
    }

    private void handleCustomerLogin() {
        System.out.println("\n--- CUSTOMER LOGIN ---");
        System.out.print("Enter Email: ");
        String email = scanner.nextLine().trim();
        System.out.print("Enter Password: ");
        String password = scanner.nextLine().trim();

        Optional<Customer> customerOpt = customerService.login(email, password);
        if (!customerOpt.isPresent()) {
            System.out.println("\n[ERROR] Invalid credentials or customer not found.");
            return;
        }

        Customer loggedInCustomer = customerOpt.get();
        System.out.println("\n[SUCCESS] Login successful! Welcome Customer ID: " + loggedInCustomer.getCustomerId() +
                           " (" + loggedInCustomer.getEmail() + ")");
        handleCustomerSessionMenu(loggedInCustomer);
    }

    private void handleCustomerSessionMenu(Customer customer) {
        boolean sessionActive = true;
        while (sessionActive) {
            // Refresh customer data to display latest credit
            Optional<Customer> latestCustomerOpt = customerService.getCustomerById(customer.getCustomerId());
            if (latestCustomerOpt.isPresent()) {
                customer = latestCustomerOpt.get();
            }

            System.out.println("\n==============================================");
            System.out.println(" CUSTOMER PORTAL - ID: " + customer.getCustomerId() + " | Credit: ₹" + customer.getCredit());
            System.out.println("==============================================");
            System.out.println("1. Display All Products");
            System.out.println("2. Display Available Products (In Stock)");
            System.out.println("3. Search Products by Price Range");
            System.out.println("4. Search Products by Minimum Stock");
            System.out.println("5. Place an Order");
            System.out.println("6. View Customer Order History");
            System.out.println("7. Generate Customer Invoice");
            System.out.println("8. View Customer Order Statistics");
            System.out.println("9. Logout");
            System.out.print("Enter choice (1-9): ");

            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1":
                    displayProducts(productService.getAllProducts(), "ALL PRODUCTS");
                    break;
                case "2":
                    displayProducts(productService.getAvailableProducts(), "AVAILABLE PRODUCTS (IN STOCK)");
                    break;
                case "3":
                    handleSearchProductsByPrice();
                    break;
                case "4":
                    handleSearchProductsByStock();
                    break;
                case "5":
                    handlePlaceOrder(customer);
                    break;
                case "6":
                    handleCustomerOrderHistoryMenu(customer);
                    break;
                case "7":
                    handleGenerateInvoice(customer);
                    break;
                case "8":
                    handleCustomerStatistics(customer);
                    break;
                case "9":
                    sessionActive = false;
                    System.out.println("[INFO] Logged out successfully.");
                    break;
                default:
                    System.out.println("[ERROR] Invalid choice. Please select 1-9.");
            }
        }
    }

    private void displayProducts(List<Product> products, String title) {
        System.out.println("\n---------------------------------------------");
        System.out.println(" " + title);
        System.out.println("---------------------------------------------");
        if (products == null || products.isEmpty()) {
            System.out.println("No products found.");
            return;
        }
        System.out.printf("%-15s %-15s %-10s%n", "Product No", "Price", "Stock");
        System.out.println("---------------------------------------------");
        for (Product p : products) {
            System.out.printf("%-15s ₹%-14.2f %-10d%n", p.getProductNo(), p.getPrice(), p.getStock());
        }
        System.out.println("---------------------------------------------");
    }

    private void handleSearchProductsByPrice() {
        System.out.print("Enter Minimum Price: ");
        BigDecimal min = parseBigDecimal(scanner.nextLine());
        System.out.print("Enter Maximum Price: ");
        BigDecimal max = parseBigDecimal(scanner.nextLine());

        if (min == null || max == null) {
            System.out.println("[ERROR] Invalid price input.");
            return;
        }

        try {
            List<Product> products = productService.searchProductsByPrice(min, max);
            displayProducts(products, "PRODUCTS IN PRICE RANGE ₹" + min + " - ₹" + max);
        } catch (BusinessException e) {
            System.out.println("[ERROR] " + e.getMessage());
        }
    }

    private void handleSearchProductsByStock() {
        System.out.print("Enter Minimum Stock Quantity: ");
        Integer minStock = parseInteger(scanner.nextLine());
        if (minStock == null) {
            System.out.println("[ERROR] Invalid stock quantity.");
            return;
        }

        try {
            List<Product> products = productService.searchProductsByStock(minStock);
            displayProducts(products, "PRODUCTS WITH STOCK >= " + minStock);
        } catch (BusinessException e) {
            System.out.println("[ERROR] " + e.getMessage());
        }
    }

    private void handlePlaceOrder(Customer customer) {
        System.out.println("\n--- PLACE AN ORDER ---");
        System.out.print("Enter Product Number: ");
        String productNo = scanner.nextLine().trim();
        System.out.print("Enter Quantity: ");
        Integer quantity = parseInteger(scanner.nextLine());

        if (quantity == null) {
            System.out.println("[ERROR] Invalid quantity.");
            return;
        }

        try {
            Order order = orderService.placeOrder(customer.getCustomerId(), productNo, quantity);
            System.out.println("\n[SUCCESS] Order placed successfully!");
            System.out.println("Order No   : " + order.getOrderNo());
            System.out.println("Order Date : " + order.getOrderDate());
            System.out.println("Product No : " + order.getProductNo());
            System.out.println("Quantity   : " + order.getQuantity());
        } catch (BusinessException e) {
            System.out.println("\n[ORDER FAILED] " + e.getMessage());
        }
    }

    private void handleCustomerOrderHistoryMenu(Customer customer) {
        System.out.println("\n--- ORDER HISTORY OPTIONS ---");
        System.out.println("1. All Orders");
        System.out.println("2. Orders Placed After a Date");
        System.out.println("3. Orders Placed Before a Date");
        System.out.println("4. Orders Placed Within Date Range");
        System.out.print("Enter choice (1-4): ");

        String subChoice = scanner.nextLine().trim();
        List<Order> orders;
        try {
            switch (subChoice) {
                case "1":
                    orders = orderService.getCustomerOrderHistory(customer.getCustomerId());
                    displayOrders(orders, "ALL ORDERS FOR CUSTOMER ID " + customer.getCustomerId());
                    break;
                case "2":
                    System.out.print("Enter Date (YYYY-MM-DD): ");
                    LocalDate afterDate = parseDate(scanner.nextLine());
                    if (afterDate == null) return;
                    orders = orderService.getCustomerOrdersAfterDate(customer.getCustomerId(), afterDate);
                    displayOrders(orders, "ORDERS PLACED AFTER " + afterDate);
                    break;
                case "3":
                    System.out.print("Enter Date (YYYY-MM-DD): ");
                    LocalDate beforeDate = parseDate(scanner.nextLine());
                    if (beforeDate == null) return;
                    orders = orderService.getCustomerOrdersBeforeDate(customer.getCustomerId(), beforeDate);
                    displayOrders(orders, "ORDERS PLACED BEFORE " + beforeDate);
                    break;
                case "4":
                    System.out.print("Enter Start Date (YYYY-MM-DD): ");
                    LocalDate startDate = parseDate(scanner.nextLine());
                    System.out.print("Enter End Date (YYYY-MM-DD): ");
                    LocalDate endDate = parseDate(scanner.nextLine());
                    if (startDate == null || endDate == null) return;
                    orders = orderService.getCustomerOrdersInDateRange(customer.getCustomerId(), startDate, endDate);
                    displayOrders(orders, "ORDERS BETWEEN " + startDate + " AND " + endDate);
                    break;
                default:
                    System.out.println("[ERROR] Invalid choice.");
            }
        } catch (BusinessException e) {
            System.out.println("[ERROR] " + e.getMessage());
        }
    }

    private void displayOrders(List<Order> orders, String title) {
        System.out.println("\n---------------------------------------------");
        System.out.println(" " + title);
        System.out.println("---------------------------------------------");
        if (orders == null || orders.isEmpty()) {
            System.out.println("No orders found.");
            return;
        }
        System.out.printf("%-12s %-12s %-12s %-10s%n", "Order No", "Date", "Product", "Quantity");
        System.out.println("---------------------------------------------");
        for (Order o : orders) {
            System.out.printf("%-12d %-12s %-12s %-10d%n", o.getOrderNo(), o.getOrderDate(), o.getProductNo(), o.getQuantity());
        }
        System.out.println("---------------------------------------------");
    }

    private void handleGenerateInvoice(Customer customer) {
        try {
            CustomerInvoice invoice = orderService.generateCustomerInvoice(customer.getCustomerId());
            System.out.println("\n=============================================");
            System.out.println("                 CUSTOMER INVOICE            ");
            System.out.println("=============================================");
            System.out.println("Customer ID : " + invoice.getCustomerId());
            System.out.println("Email       : " + invoice.getCustomerEmail());
            System.out.println("---------------------------------------------");
            System.out.printf("%-11s %-10s %-6s %-8s %-10s%n", "Order No", "Product", "Qty", "Price", "Amount");
            System.out.println("---------------------------------------------");
            if (invoice.getOrderDetails().isEmpty()) {
                System.out.println("No orders found for invoice.");
            } else {
                for (OrderDetail detail : invoice.getOrderDetails()) {
                    System.out.printf("%-11d %-10s %-6d %-8.0f %-10.0f%n",
                            detail.getOrderNo(),
                            detail.getProductNo(),
                            detail.getQuantity(),
                            detail.getProductPrice(),
                            detail.getOrderAmount());
                }
            }
            System.out.println("---------------------------------------------");
            System.out.printf("TOTAL                               ₹%.0f%n", invoice.getTotalInvoiceAmount());
            System.out.println("=============================================");
        } catch (BusinessException e) {
            System.out.println("[ERROR] " + e.getMessage());
        }
    }

    private void handleCustomerStatistics(Customer customer) {
        try {
            CustomerInvoice invoice = orderService.generateCustomerInvoice(customer.getCustomerId());
            System.out.println("\n=============================================");
            System.out.println("         CUSTOMER ORDER STATISTICS           ");
            System.out.println("=============================================");
            System.out.println("Customer ID        : " + customer.getCustomerId());
            System.out.println("Total Orders       : " + invoice.getNumberOfOrders());
            System.out.printf("Total Amount Spent : ₹%.2f%n", invoice.getTotalInvoiceAmount());

            if (invoice.getHighestValueOrder() != null) {
                OrderDetail h = invoice.getHighestValueOrder();
                System.out.printf("Highest Value Order: Order #%d (₹%.2f)%n", h.getOrderNo(), h.getOrderAmount());
            } else {
                System.out.println("Highest Value Order: N/A");
            }

            if (invoice.getLowestValueOrder() != null) {
                OrderDetail l = invoice.getLowestValueOrder();
                System.out.printf("Lowest Value Order : Order #%d (₹%.2f)%n", l.getOrderNo(), l.getOrderAmount());
            } else {
                System.out.println("Lowest Value Order : N/A");
            }
            System.out.println("=============================================");
        } catch (BusinessException e) {
            System.out.println("[ERROR] " + e.getMessage());
        }
    }

    private void handleAnalysisMenu() {
        boolean back = false;
        while (!back) {
            System.out.println("\n--- SALES ANALYSIS ---");
            System.out.println("1. Customer Purchase Analysis");
            System.out.println("2. Product Sales Analysis");
            System.out.println("3. Product Revenue Analysis");
            System.out.println("4. Order Date Analysis");
            System.out.println("5. Monthly Sales Analysis");
            System.out.println("6. Back");
            System.out.print("Enter choice (1-6): ");

            String choice = scanner.nextLine().trim();
            try {
                switch (choice) {
                    case "1":
                        handleCustomerPurchaseAnalysis();
                        break;
                    case "2":
                        displayProductSalesAnalysis();
                        break;
                    case "3":
                        displayProductRevenueAnalysis();
                        break;
                    case "4":
                        handleOrderDateAnalysis();
                        break;
                    case "5":
                        displayMonthlySalesAnalysis();
                        break;
                    case "6":
                        back = true;
                        break;
                    default:
                        System.out.println("[ERROR] Invalid choice.");
                }
            } catch (BusinessException e) {
                System.out.println("[ERROR] " + e.getMessage());
            }
        }
    }

    private void handleCustomerPurchaseAnalysis() {
        System.out.print("Enter minimum purchase amount (leave blank for all customers): ");
        String input = scanner.nextLine().trim();
        List<CustomerPurchase> purchases;
        String title;
        if (input.isEmpty()) {
            purchases = analysisService.getCustomerPurchases();
            title = "CUSTOMER PURCHASE ANALYSIS";
        } else {
            BigDecimal amount = parseBigDecimal(input);
            if (amount == null) {
                System.out.println("[ERROR] Invalid purchase amount.");
                return;
            }
            purchases = analysisService.getCustomerPurchasesGreaterThan(amount);
            title = "CUSTOMERS WITH PURCHASES ABOVE ₹" + amount;
        }

        System.out.println("\n---------------------------------------------");
        System.out.println(" " + title);
        System.out.println("---------------------------------------------");
        if (purchases.isEmpty()) {
            System.out.println("No customers found.");
            return;
        }
        System.out.printf("%-14s %-25s %-16s%n", "Customer ID", "Email", "Total Purchase");
        System.out.println("---------------------------------------------");
        for (CustomerPurchase purchase : purchases) {
            System.out.printf("%-14d %-25s ₹%-15.2f%n", purchase.getCustomerId(),
                    purchase.getCustomerEmail(), purchase.getTotalPurchase());
        }
    }

    private void displayProductSalesAnalysis() {
        List<ProductSales> sales = analysisService.getProductSales();
        System.out.println("\n---------------------------------------------");
        System.out.println(" PRODUCT SALES ANALYSIS");
        System.out.println("---------------------------------------------");
        if (sales.isEmpty()) {
            System.out.println("No products found.");
            return;
        }
        System.out.printf("%-20s %-12s%n", "Product No", "Units Sold");
        System.out.println("---------------------------------------------");
        for (ProductSales productSales : sales) {
            System.out.printf("%-20s %-12d%n", productSales.getProductNo(), productSales.getUnitsSold());
        }
        Optional<ProductSales> bestSeller = analysisService.getBestSellingProduct();
        if (bestSeller.isPresent()) {
            System.out.println("Best Selling Product: " + bestSeller.get().getProductNo()
                    + " (" + bestSeller.get().getUnitsSold() + " units)");
        } else {
            System.out.println("Best Selling Product: N/A (no products sold)");
        }
    }

    private void displayProductRevenueAnalysis() {
        List<ProductRevenue> revenues = analysisService.getProductRevenues();
        System.out.println("\n---------------------------------------------");
        System.out.println(" PRODUCT REVENUE ANALYSIS");
        System.out.println("---------------------------------------------");
        if (revenues.isEmpty()) {
            System.out.println("No products found.");
            return;
        }
        System.out.printf("%-20s %-16s%n", "Product No", "Revenue");
        System.out.println("---------------------------------------------");
        for (ProductRevenue revenue : revenues) {
            System.out.printf("%-20s ₹%-15.2f%n", revenue.getProductNo(), revenue.getTotalRevenue());
        }
        Optional<ProductRevenue> highestRevenue = analysisService.getHighestRevenueProduct();
        if (highestRevenue.isPresent()) {
            System.out.printf("Highest Revenue Product: %s (₹%.2f)%n", highestRevenue.get().getProductNo(),
                    highestRevenue.get().getTotalRevenue());
        } else {
            System.out.println("Highest Revenue Product: N/A (no revenue generated)");
        }
    }

    private void handleOrderDateAnalysis() {
        System.out.print("Enter From Date (YYYY-MM-DD): ");
        LocalDate startDate = parseDate(scanner.nextLine());
        System.out.print("Enter To Date (YYYY-MM-DD): ");
        LocalDate endDate = parseDate(scanner.nextLine());
        if (startDate == null || endDate == null) {
            return;
        }

        List<OrderDetail> orders = analysisService.getOrdersInDateRange(startDate, endDate);
        System.out.println("\n---------------------------------------------");
        System.out.println(" ORDERS FROM " + startDate + " TO " + endDate);
        System.out.println("---------------------------------------------");
        if (orders.isEmpty()) {
            System.out.println("No orders found.");
            return;
        }
        System.out.printf("%-10s %-12s %-12s %-10s %-8s %-12s%n",
                "Order No", "Date", "Customer", "Product", "Qty", "Amount");
        System.out.println("---------------------------------------------");
        for (OrderDetail order : orders) {
            System.out.printf("%-10d %-12s %-12d %-10s %-8d ₹%-11.2f%n", order.getOrderNo(),
                    order.getOrderDate(), order.getCustomerId(), order.getProductNo(), order.getQuantity(),
                    order.getOrderAmount());
        }
    }

    private void displayMonthlySalesAnalysis() {
        List<MonthlySales> monthlySales = analysisService.getMonthlySales();
        System.out.println("\n---------------------------------------------");
        System.out.println(" MONTHLY SALES ANALYSIS");
        System.out.println("---------------------------------------------");
        if (monthlySales.isEmpty()) {
            System.out.println("No orders found.");
            return;
        }
        System.out.printf("%-15s %-16s%n", "Month", "Total Sales");
        System.out.println("---------------------------------------------");
        for (MonthlySales sale : monthlySales) {
            System.out.printf("%-15s ₹%-15.2f%n", sale.getMonth(), sale.getTotalSales());
        }
    }

    private void handleRegisterCustomer() {
        System.out.println("\n--- NEW CUSTOMER REGISTRATION ---");
        System.out.print("Enter Email: ");
        String email = scanner.nextLine().trim();

        System.out.print("Enter Password: ");
        String password = scanner.nextLine().trim();

        System.out.print("Enter Initial Available Credit: ");
        BigDecimal credit = parseBigDecimal(scanner.nextLine());

        if (credit == null) {
            System.out.println("[ERROR] Credit must be a valid non-negative number.");
            return;
        }

        try {
            Customer newCustomer = new Customer(password, email, credit);
            Customer savedCustomer = customerService.createCustomer(newCustomer);
            System.out.println("\n[SUCCESS] Customer registered successfully with ID: "
                    + savedCustomer.getCustomerId());
        } catch (BusinessException e) {
            System.out.println("\n[REGISTRATION FAILED] " + e.getMessage());
        }
    }

    private void handleProductManagementMenu() {
        boolean back = false;
        while (!back) {
            System.out.println("\n--- PRODUCT MANAGEMENT MENU ---");
            System.out.println("1. Create New Product");
            System.out.println("2. Display All Products");
            System.out.println("3. Display All Customers");
            System.out.println("4. Back to Main Menu");
            System.out.print("Enter choice (1-4): ");

            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1":
                    handleCreateProduct();
                    break;
                case "2":
                    displayProducts(productService.getAllProducts(), "ALL PRODUCTS");
                    break;
                case "3":
                    displayAllCustomers();
                    break;
                case "4":
                    back = true;
                    break;
                default:
                    System.out.println("[ERROR] Invalid choice.");
            }
        }
    }

    private void handleCreateProduct() {
        System.out.println("\n--- CREATE PRODUCT ---");
        System.out.print("Enter Product Number (e.g., P101): ");
        String productNo = scanner.nextLine().trim();
        System.out.print("Enter Product Price: ");
        BigDecimal price = parseBigDecimal(scanner.nextLine());
        System.out.print("Enter Initial Stock Quantity: ");
        Integer stock = parseInteger(scanner.nextLine());

        if (price == null || stock == null) {
            System.out.println("[ERROR] Price and stock must be valid numbers.");
            return;
        }

        try {
            Product product = new Product(productNo, price, stock);
            productService.createProduct(product);
            System.out.println("\n[SUCCESS] Product created successfully!");
        } catch (BusinessException e) {
            System.out.println("\n[CREATION FAILED] " + e.getMessage());
        }
    }

    private void displayAllCustomers() {
        List<Customer> customers = customerService.getAllCustomers();
        System.out.println("\n---------------------------------------------");
        System.out.println(" REGISTERED CUSTOMERS");
        System.out.println("---------------------------------------------");
        if (customers.isEmpty()) {
            System.out.println("No customers registered.");
            return;
        }
        System.out.printf("%-15s %-25s %-15s%n", "Customer ID", "Email", "Credit");
        System.out.println("---------------------------------------------");
        for (Customer c : customers) {
            System.out.printf("%-15d %-25s ₹%-14.2f%n", c.getCustomerId(), c.getEmail(), c.getCredit());
        }
        System.out.println("---------------------------------------------");
    }


    private Long parseLong(String input) {
        try {
            return Long.parseLong(input.trim());
        } catch (Exception e) {
            return null;
        }
    }

    private Integer parseInteger(String input) {
        try {
            return Integer.parseInt(input.trim());
        } catch (Exception e) {
            return null;
        }
    }

    private BigDecimal parseBigDecimal(String input) {
        try {
            return new BigDecimal(input.trim());
        } catch (Exception e) {
            return null;
        }
    }

    private LocalDate parseDate(String input) {
        try {
            return LocalDate.parse(input.trim(), dateFormatter);
        } catch (DateTimeParseException e) {
            System.out.println("[ERROR] Invalid date format. Please use YYYY-MM-DD.");
            return null;
        }
    }
}
