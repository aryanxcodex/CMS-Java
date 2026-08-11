package org.example.model;

import java.math.BigDecimal;
import java.util.Objects;

public class Product {
    private String productNo;
    private BigDecimal price;
    private int stock;

    public Product() {
    }

    public Product(String productNo, BigDecimal price, int stock) {
        this.productNo = productNo;
        this.price = price;
        this.stock = stock;
    }

    public String getProductNo() {
        return productNo;
    }

    public void setProductNo(String productNo) {
        this.productNo = productNo;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public int getStock() {
        return stock;
    }

    public void setStock(int stock) {
        this.stock = stock;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Product product = (Product) o;
        return Objects.equals(productNo, product.productNo);
    }

    @Override
    public int hashCode() {
        return Objects.hash(productNo);
    }

    @Override
    public String toString() {
        return "Product{" +
                "productNo='" + productNo + '\'' +
                ", price=" + price +
                ", stock=" + stock +
                '}';
    }
}
