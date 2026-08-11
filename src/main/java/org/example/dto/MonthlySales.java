package org.example.dto;

import java.math.BigDecimal;
import java.time.YearMonth;

public class MonthlySales {
    private final YearMonth month;
    private final BigDecimal totalSales;

    public MonthlySales(YearMonth month, BigDecimal totalSales) {
        this.month = month;
        this.totalSales = totalSales;
    }

    public YearMonth getMonth() {
        return month;
    }

    public BigDecimal getTotalSales() {
        return totalSales;
    }
}
