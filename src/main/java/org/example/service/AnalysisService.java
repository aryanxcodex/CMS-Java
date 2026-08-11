package org.example.service;

import org.example.dto.CustomerPurchase;
import org.example.dto.MonthlySales;
import org.example.dto.ProductRevenue;
import org.example.dto.ProductSales;
import org.example.model.OrderDetail;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface AnalysisService {
    List<CustomerPurchase> getCustomerPurchases();
    List<CustomerPurchase> getCustomerPurchasesGreaterThan(BigDecimal amount);
    List<ProductSales> getProductSales();
    Optional<ProductSales> getBestSellingProduct();
    List<ProductRevenue> getProductRevenues();
    Optional<ProductRevenue> getHighestRevenueProduct();
    List<OrderDetail> getOrdersInDateRange(LocalDate startDate, LocalDate endDate);
    List<MonthlySales> getMonthlySales();
}
