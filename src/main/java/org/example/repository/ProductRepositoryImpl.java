package org.example.repository;

import org.example.exception.BusinessException;
import org.example.model.Product;
import org.example.util.DatabaseConnectionUtil;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ProductRepositoryImpl implements ProductRepository {

    @Override
    public Product save(Product product) {
        String sql = "INSERT INTO products (product_no, price, stock) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, product.getProductNo());
            ps.setBigDecimal(2, product.getPrice());
            ps.setInt(3, product.getStock());
            ps.executeUpdate();
            return product;
        } catch (SQLException e) {
            throw new BusinessException("Database error saving product: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Product> findByProductNo(String productNo) {
        String sql = "SELECT product_no, price, stock FROM products WHERE product_no = ?";
        try (Connection conn = DatabaseConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, productNo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToProduct(rs));
                }
            }
        } catch (SQLException e) {
            throw new BusinessException("Database error searching product: " + e.getMessage(), e);
        }
        return Optional.empty();
    }

    @Override
    public List<Product> findAll() {
        String sql = "SELECT product_no, price, stock FROM products ORDER BY product_no";
        List<Product> products = new ArrayList<>();
        try (Connection conn = DatabaseConnectionUtil.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                products.add(mapResultSetToProduct(rs));
            }
        } catch (SQLException e) {
            throw new BusinessException("Database error fetching all products: " + e.getMessage(), e);
        }
        return products;
    }

    @Override
    public List<Product> findAvailableProducts() {
        String sql = "SELECT product_no, price, stock FROM products WHERE stock > 0 ORDER BY product_no";
        List<Product> products = new ArrayList<>();
        try (Connection conn = DatabaseConnectionUtil.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                products.add(mapResultSetToProduct(rs));
            }
        } catch (SQLException e) {
            throw new BusinessException("Database error fetching available products: " + e.getMessage(), e);
        }
        return products;
    }

    @Override
    public List<Product> findByPriceRange(BigDecimal minPrice, BigDecimal maxPrice) {
        String sql = "SELECT product_no, price, stock FROM products WHERE price >= ? AND price <= ? ORDER BY price ASC";
        List<Product> products = new ArrayList<>();
        try (Connection conn = DatabaseConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBigDecimal(1, minPrice);
            ps.setBigDecimal(2, maxPrice);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    products.add(mapResultSetToProduct(rs));
                }
            }
        } catch (SQLException e) {
            throw new BusinessException("Database error searching products by price range: " + e.getMessage(), e);
        }
        return products;
    }

    @Override
    public List<Product> findByMinStock(int minStock) {
        String sql = "SELECT product_no, price, stock FROM products WHERE stock >= ? ORDER BY stock DESC";
        List<Product> products = new ArrayList<>();
        try (Connection conn = DatabaseConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, minStock);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    products.add(mapResultSetToProduct(rs));
                }
            }
        } catch (SQLException e) {
            throw new BusinessException("Database error searching products by min stock: " + e.getMessage(), e);
        }
        return products;
    }

    @Override
    public boolean updateStock(Connection conn, String productNo, int newStock) {
        String sql = "UPDATE products SET stock = ? WHERE product_no = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, newStock);
            ps.setString(2, productNo);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new BusinessException("Database error updating product stock: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean existsByProductNo(String productNo) {
        String sql = "SELECT 1 FROM products WHERE product_no = ?";
        try (Connection conn = DatabaseConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, productNo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new BusinessException("Database error checking product existence: " + e.getMessage(), e);
        }
    }

    private Product mapResultSetToProduct(ResultSet rs) throws SQLException {
        return new Product(
                rs.getString("product_no"),
                rs.getBigDecimal("price"),
                rs.getInt("stock")
        );
    }
}
