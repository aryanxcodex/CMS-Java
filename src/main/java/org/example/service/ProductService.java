package org.example.service;

import org.example.model.Product;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface ProductService {
    Product createProduct(Product product);
    Optional<Product> getProductByNo(String productNo);
    List<Product> getAllProducts();
    List<Product> getAvailableProducts();
    List<Product> searchProductsByPrice(BigDecimal minPrice, BigDecimal maxPrice);
    List<Product> searchProductsByStock(int minStock);
}
