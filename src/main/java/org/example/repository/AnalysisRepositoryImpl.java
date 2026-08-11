package org.example.repository;

import org.example.dto.CustomerPurchase;
import org.example.dto.MonthlySales;
import org.example.dto.ProductRevenue;
import org.example.dto.ProductSales;
import org.example.exception.BusinessException;
import org.example.model.OrderDetail;
import org.example.util.DatabaseConnectionUtil;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

public class AnalysisRepositoryImpl implements AnalysisRepository {

    private static final String ORDER_AMOUNT = "COALESCE(SUM(p.price * o.quantity), 0)";

    @Override
    public List<CustomerPurchase> findCustomerPurchases() {
        String sql = "SELECT c.customer_id, c.email, " + ORDER_AMOUNT + " AS total_purchase "
                + "FROM customers c "
                + "LEFT JOIN orders o ON c.customer_id = o.customer_id "
                + "LEFT JOIN products p ON o.product_no = p.product_no "
                + "GROUP BY c.customer_id, c.email ORDER BY total_purchase DESC, c.customer_id ASC";
        List<CustomerPurchase> purchases = new ArrayList<>();
        try (Connection connection = DatabaseConnectionUtil.getConnection();
             Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(sql)) {
            while (resultSet.next()) {
                purchases.add(mapCustomerPurchase(resultSet));
            }
        } catch (SQLException e) {
            throw new BusinessException("Database error fetching customer purchase analysis: " + e.getMessage(), e);
        }
        return purchases;
    }

    @Override
    public List<CustomerPurchase> findCustomerPurchasesGreaterThan(BigDecimal amount) {
        String sql = "SELECT c.customer_id, c.email, " + ORDER_AMOUNT + " AS total_purchase "
                + "FROM customers c "
                + "LEFT JOIN orders o ON c.customer_id = o.customer_id "
                + "LEFT JOIN products p ON o.product_no = p.product_no "
                + "GROUP BY c.customer_id, c.email "
                + "HAVING " + ORDER_AMOUNT + " > ? "
                + "ORDER BY total_purchase DESC, c.customer_id ASC";
        List<CustomerPurchase> purchases = new ArrayList<>();
        try (Connection connection = DatabaseConnectionUtil.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setBigDecimal(1, amount);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    purchases.add(mapCustomerPurchase(resultSet));
                }
            }
        } catch (SQLException e) {
            throw new BusinessException("Database error filtering customer purchase analysis: " + e.getMessage(), e);
        }
        return purchases;
    }

    @Override
    public List<ProductSales> findProductSales() {
        String sql = "SELECT p.product_no, COALESCE(SUM(o.quantity), 0) AS units_sold "
                + "FROM products p LEFT JOIN orders o ON p.product_no = o.product_no "
                + "GROUP BY p.product_no ORDER BY units_sold DESC, p.product_no ASC";
        List<ProductSales> sales = new ArrayList<>();
        try (Connection connection = DatabaseConnectionUtil.getConnection();
             Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(sql)) {
            while (resultSet.next()) {
                sales.add(new ProductSales(resultSet.getString("product_no"), resultSet.getLong("units_sold")));
            }
        } catch (SQLException e) {
            throw new BusinessException("Database error fetching product sales analysis: " + e.getMessage(), e);
        }
        return sales;
    }

    @Override
    public List<ProductRevenue> findProductRevenues() {
        String sql = "SELECT p.product_no, " + ORDER_AMOUNT + " AS total_revenue "
                + "FROM products p LEFT JOIN orders o ON p.product_no = o.product_no "
                + "GROUP BY p.product_no ORDER BY total_revenue DESC, p.product_no ASC";
        List<ProductRevenue> revenues = new ArrayList<>();
        try (Connection connection = DatabaseConnectionUtil.getConnection();
             Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(sql)) {
            while (resultSet.next()) {
                revenues.add(new ProductRevenue(resultSet.getString("product_no"), resultSet.getBigDecimal("total_revenue")));
            }
        } catch (SQLException e) {
            throw new BusinessException("Database error fetching product revenue analysis: " + e.getMessage(), e);
        }
        return revenues;
    }

    @Override
    public List<OrderDetail> findOrderDetailsByDateRange(LocalDate startDate, LocalDate endDate) {
        String sql = "SELECT o.order_no, o.order_date, o.customer_id, c.email AS customer_email, "
                + "o.product_no, p.price AS product_price, o.quantity, "
                + "(p.price * o.quantity) AS order_amount "
                + "FROM orders o JOIN customers c ON o.customer_id = c.customer_id "
                + "JOIN products p ON o.product_no = p.product_no "
                + "WHERE o.order_date >= ? AND o.order_date <= ? ORDER BY o.order_date ASC, o.order_no ASC";
        List<OrderDetail> details = new ArrayList<>();
        try (Connection connection = DatabaseConnectionUtil.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setDate(1, Date.valueOf(startDate));
            statement.setDate(2, Date.valueOf(endDate));
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    details.add(mapOrderDetail(resultSet));
                }
            }
        } catch (SQLException e) {
            throw new BusinessException("Database error fetching date-based order analysis: " + e.getMessage(), e);
        }
        return details;
    }

    @Override
    public List<MonthlySales> findMonthlySales() {
        String sql = "SELECT DATE_TRUNC('month', o.order_date)::date AS sales_month, "
                + "SUM(p.price * o.quantity) AS total_sales "
                + "FROM orders o JOIN products p ON o.product_no = p.product_no "
                + "GROUP BY DATE_TRUNC('month', o.order_date) ORDER BY sales_month ASC";
        List<MonthlySales> sales = new ArrayList<>();
        try (Connection connection = DatabaseConnectionUtil.getConnection();
             Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(sql)) {
            while (resultSet.next()) {
                sales.add(new MonthlySales(
                        YearMonth.from(resultSet.getDate("sales_month").toLocalDate()),
                        resultSet.getBigDecimal("total_sales")));
            }
        } catch (SQLException e) {
            throw new BusinessException("Database error fetching monthly sales analysis: " + e.getMessage(), e);
        }
        return sales;
    }

    private CustomerPurchase mapCustomerPurchase(ResultSet resultSet) throws SQLException {
        return new CustomerPurchase(
                resultSet.getLong("customer_id"),
                resultSet.getString("email"),
                resultSet.getBigDecimal("total_purchase"));
    }

    private OrderDetail mapOrderDetail(ResultSet resultSet) throws SQLException {
        return new OrderDetail(
                resultSet.getLong("order_no"),
                resultSet.getDate("order_date").toLocalDate(),
                resultSet.getLong("customer_id"),
                resultSet.getString("customer_email"),
                resultSet.getString("product_no"),
                resultSet.getBigDecimal("product_price"),
                resultSet.getInt("quantity"),
                resultSet.getBigDecimal("order_amount"));
    }
}
