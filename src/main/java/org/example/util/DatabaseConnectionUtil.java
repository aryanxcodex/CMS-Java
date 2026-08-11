package org.example.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class DatabaseConnectionUtil {

    private static final String DATABASE_PROPERTIES_FILE = "db.properties";
    private static String url;
    private static String user;
    private static String password;

    static {
        loadDatabaseProperties();

        try {
            Class.forName("org.postgresql.Driver");
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("PostgreSQL JDBC Driver not found in classpath", e);
        }
    }

    private static void loadDatabaseProperties() {
        Properties properties = new Properties();

        try (InputStream inputStream = DatabaseConnectionUtil.class.getClassLoader()
                .getResourceAsStream(DATABASE_PROPERTIES_FILE)) {
            if (inputStream == null) {
                throw new IllegalStateException(DATABASE_PROPERTIES_FILE + " was not found on the classpath");
            }

            properties.load(inputStream);
            url = getRequiredProperty(properties, "db.url");
            user = getRequiredProperty(properties, "db.user");
            password = getRequiredProperty(properties, "db.password");
        } catch (IOException e) {
            throw new IllegalStateException("Unable to load " + DATABASE_PROPERTIES_FILE, e);
        }
    }

    private static String getRequiredProperty(Properties properties, String propertyName) {
        String value = properties.getProperty(propertyName);
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalStateException("Required property '" + propertyName + "' is missing from "
                    + DATABASE_PROPERTIES_FILE);
        }
        return value;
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
