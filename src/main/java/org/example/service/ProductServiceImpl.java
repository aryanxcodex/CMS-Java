package org.example.service;

import org.example.exception.ValidationException;
import org.example.model.Product;
import org.example.repository.ProductRepository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;

    public ProductServiceImpl(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Override
    public Product createProduct(Product product) {
        if (product == null) {
            throw new ValidationException("Product cannot be null.");
        }
        if (product.getProductNo() == null || product.getProductNo().trim().isEmpty()) {
            throw new ValidationException("Product number cannot be empty.");
        }
        String pNo = product.getProductNo().trim();
        if (productRepository.existsByProductNo(pNo)) {
            throw new ValidationException("Product number '" + pNo + "' already exists.");
        }
        if (product.getPrice() == null || product.getPrice().compareTo(BigDecimal.ZERO) <= 0) {
            throw new ValidationException("Product price must be greater than zero.");
        }
        if (product.getStock() < 0) {
            throw new ValidationException("Product stock cannot be negative.");
        }

        product.setProductNo(pNo);
        return productRepository.save(product);
    }

    @Override
    public Optional<Product> getProductByNo(String productNo) {
        if (productNo == null || productNo.trim().isEmpty()) {
            return Optional.empty();
        }
        return productRepository.findByProductNo(productNo.trim());
    }

    @Override
    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    @Override
    public List<Product> getAvailableProducts() {
        return productRepository.findAvailableProducts();
    }

    @Override
    public List<Product> searchProductsByPrice(BigDecimal minPrice, BigDecimal maxPrice) {
        if (minPrice == null) minPrice = BigDecimal.ZERO;
        if (maxPrice == null) maxPrice = new BigDecimal("999999999.99");
        if (minPrice.compareTo(maxPrice) > 0) {
            throw new ValidationException("Minimum price cannot be greater than maximum price.");
        }
        return productRepository.findByPriceRange(minPrice, maxPrice);
    }

    @Override
    public List<Product> searchProductsByStock(int minStock) {
        if (minStock < 0) {
            throw new ValidationException("Minimum stock quantity cannot be negative.");
        }
        return productRepository.findByMinStock(minStock);
    }
}
