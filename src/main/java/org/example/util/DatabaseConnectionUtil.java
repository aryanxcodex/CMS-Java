package org.example.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnectionUtil {

    private static String url = System.getProperty("db.url", 
            System.getenv().getOrDefault("DB_URL", "jdbc:postgresql://localhost:5432/customer_order_db"));
    private static String user = System.getProperty("db.user", 
            System.getenv().getOrDefault("DB_USER", "aryan"));
    private static String password = System.getProperty("db.password", 
            System.getenv().getOrDefault("DB_PASSWORD", "aryan"));

    static {
        try {
            Class.forName("org.postgresql.Driver");
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("PostgreSQL JDBC Driver not found in classpath", e);
        }
    }

    public static void setCredentials(String jdbcUrl, String dbUser, String dbPassword) {
        url = jdbcUrl;
        user = dbUser;
        password = dbPassword;
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }

    public static String getUrl() {
        return url;
    }

    public static String getUser() {
        return user;
    }
}
