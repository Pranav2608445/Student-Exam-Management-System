package com.exam;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Central JDBC connection helper.
 *
 * Configure credentials with environment variables:
 * DB_URL, DB_USER and DB_PASSWORD.
 */
public final class DBConnection {
    private static final String DEFAULT_URL =
            "jdbc:mysql://localhost:3306/student_exam_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Kolkata";

    private DBConnection() {
        // Utility class.
    }

    public static Connection getConnection() throws SQLException {
        String url = environmentOrDefault("DB_URL", DEFAULT_URL);
        String user = environmentOrDefault("DB_USER", "root");
        String password = environmentOrDefault("DB_PASSWORD", "");

        return DriverManager.getConnection(url, user, password);
    }

    private static String environmentOrDefault(String key, String fallback) {
        String value = System.getenv(key);
        return value == null || value.isBlank() ? fallback : value;
    }
}
