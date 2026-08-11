package org.example.repository;

import org.example.model.Product;

import java.math.BigDecimal;
import java.sql.Connection;
import java.util.List;
import java.util.Optional;

public interface ProductRepository {
    Product save(Product product);
    Optional<Product> findByProductNo(String productNo);
    List<Product> findAll();
    List<Product> findAvailableProducts();
    List<Product> findByPriceRange(BigDecimal minPrice, BigDecimal maxPrice);
    List<Product> findByMinStock(int minStock);
    boolean updateStock(Connection conn, String productNo, int newStock);
    boolean existsByProductNo(String productNo);
}
