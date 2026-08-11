package org.example.service;

import org.example.dto.CustomerPurchase;
import org.example.dto.MonthlySales;
import org.example.dto.ProductRevenue;
import org.example.dto.ProductSales;
import org.example.exception.ValidationException;
import org.example.model.OrderDetail;
import org.example.repository.AnalysisRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class AnalysisServiceImpl implements AnalysisService {

    private final AnalysisRepository analysisRepository;

    public AnalysisServiceImpl(AnalysisRepository analysisRepository) {
        this.analysisRepository = analysisRepository;
    }

    @Override
    public List<CustomerPurchase> getCustomerPurchases() {
        return analysisRepository.findCustomerPurchases();
    }

    @Override
    public List<CustomerPurchase> getCustomerPurchasesGreaterThan(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) < 0) {
            throw new ValidationException("Purchase amount must be a non-negative value.");
        }
        return analysisRepository.findCustomerPurchasesGreaterThan(amount);
    }

    @Override
    public List<ProductSales> getProductSales() {
        return analysisRepository.findProductSales();
    }

    @Override
    public Optional<ProductSales> getBestSellingProduct() {
        List<ProductSales> productSales = analysisRepository.findProductSales();
        return productSales.stream()
                .filter(product -> product.getUnitsSold() > 0)
                .findFirst();
    }

    @Override
    public List<ProductRevenue> getProductRevenues() {
        return analysisRepository.findProductRevenues();
    }

    @Override
    public Optional<ProductRevenue> getHighestRevenueProduct() {
        List<ProductRevenue> productRevenues = analysisRepository.findProductRevenues();
        return productRevenues.stream()
                .filter(product -> product.getTotalRevenue().compareTo(BigDecimal.ZERO) > 0)
                .findFirst();
    }

    @Override
    public List<OrderDetail> getOrdersInDateRange(LocalDate startDate, LocalDate endDate) {
        if (startDate == null || endDate == null) {
            throw new ValidationException("Both start and end dates are required.");
        }
        if (startDate.isAfter(endDate)) {
            throw new ValidationException("Start date cannot be after end date.");
        }
        return analysisRepository.findOrderDetailsByDateRange(startDate, endDate);
    }

    @Override
    public List<MonthlySales> getMonthlySales() {
        return analysisRepository.findMonthlySales();
    }
}
