package org.example.dto;

import java.math.BigDecimal;

public class ProductRevenue {
    private final String productNo;
    private final BigDecimal totalRevenue;

    public ProductRevenue(String productNo, BigDecimal totalRevenue) {
        this.productNo = productNo;
        this.totalRevenue = totalRevenue;
    }

    public String getProductNo() {
        return productNo;
    }

    public BigDecimal getTotalRevenue() {
        return totalRevenue;
    }
}
