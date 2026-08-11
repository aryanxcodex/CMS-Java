package org.example.dto;

public class ProductSales {
    private final String productNo;
    private final long unitsSold;

    public ProductSales(String productNo, long unitsSold) {
        this.productNo = productNo;
        this.unitsSold = unitsSold;
    }

    public String getProductNo() {
        return productNo;
    }

    public long getUnitsSold() {
        return unitsSold;
    }
}
