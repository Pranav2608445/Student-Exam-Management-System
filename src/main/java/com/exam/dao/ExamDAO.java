package com.exam.dao;

import com.exam.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Small JDBC data-access class. All values supplied by users are bound
 * through PreparedStatement parameters.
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

    public boolean hasAnyUsers() throws SQLException {
        String sql = "SELECT 1 FROM users LIMIT 1";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            return result.next();
        }
    }

    /**
     * Creates the first administrator only while the users table is empty.
     * Returns the new user ID, or null when setup has already been completed.
     */
    public Long createFirstAdmin(String username, String passwordHash) throws SQLException {
        String checkSql = "SELECT COUNT(*) FROM users";
        String insertSql = """
                INSERT INTO users (username, password_hash, role, active)
                VALUES (?, ?, 'ADMIN', TRUE)
                """;

        try (Connection connection = DBConnection.getConnection()) {
            connection.setAutoCommit(false);
            try {
                try (PreparedStatement check = connection.prepareStatement(checkSql);
                     ResultSet result = check.executeQuery()) {
                    result.next();
                    if (result.getLong(1) > 0) {
                        connection.rollback();
                        return null;
                    }
                }

                try (PreparedStatement insert = connection.prepareStatement(
                        insertSql, Statement.RETURN_GENERATED_KEYS)) {
                    insert.setString(1, username);
                    insert.setString(2, passwordHash);
                    insert.executeUpdate();
                    try (ResultSet keys = insert.getGeneratedKeys()) {
                        if (!keys.next()) {
                            throw new SQLException("Could not retrieve the new administrator ID.");
                        }
                        long id = keys.getLong(1);
                        connection.commit();
                        return id;
                    }
                }
            } catch (SQLException exception) {
                connection.rollback();
                throw exception;
            } finally {
                connection.setAutoCommit(true);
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
