package com.exam.dao;

import com.exam.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Initial data-access methods. All SQL uses PreparedStatement.
 */
public class ExamDAO {

    public boolean usernameExists(String username) throws SQLException {
        String sql = "SELECT 1 FROM users WHERE username = ? LIMIT 1";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, username);
            try (ResultSet result = statement.executeQuery()) {
                return result.next();
            }
        }
    }

    public LoginRecord findLoginRecord(String username) throws SQLException {
        String sql = """
                SELECT id, username, password_hash, role, active
                FROM users
                WHERE username = ?
                LIMIT 1
                """;
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, username);
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) {
                    return null;
                }
                return new LoginRecord(
                        result.getLong("id"),
                        result.getString("username"),
                        result.getString("password_hash"),
                        result.getString("role"),
                        result.getBoolean("active")
                );
            }
        }
    }

    public record LoginRecord(long id, String username, String passwordHash,
                              String role, boolean active) {
    }
}
