package org.example.repository;

import org.example.dto.CustomerPurchase;
import org.example.dto.MonthlySales;
import org.example.dto.ProductRevenue;
import org.example.dto.ProductSales;
import org.example.model.OrderDetail;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface AnalysisRepository {
    List<CustomerPurchase> findCustomerPurchases();
    List<CustomerPurchase> findCustomerPurchasesGreaterThan(BigDecimal amount);
    List<ProductSales> findProductSales();
    List<ProductRevenue> findProductRevenues();
    List<OrderDetail> findOrderDetailsByDateRange(LocalDate startDate, LocalDate endDate);
    List<MonthlySales> findMonthlySales();
}
