package com.exam.dao;

import com.exam.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * JDBC data-access class for authentication and the first administration screens.
 * All values supplied by users are bound through PreparedStatement parameters.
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
                FROM users WHERE username = ? LIMIT 1
                """;
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, username);
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) {
                    return null;
                }
                return new LoginRecord(
                        result.getLong("id"), result.getString("username"),
                        result.getString("password_hash"), result.getString("role"),
                        result.getBoolean("active"));
            }
        }
    }

    public long count(String table) throws SQLException {
        // The table name must come from this allowlist, never directly from a request.
        if (!List.of("students", "faculty", "subjects", "exams").contains(table)) {
            throw new IllegalArgumentException("Unsupported table name.");
        }
        String sql = "SELECT COUNT(*) FROM " + table;
        try (Connection connection = DBConnection.getConnection();
             Statement statement = connection.createStatement();
             ResultSet result = statement.executeQuery(sql)) {
            result.next();
            return result.getLong(1);
        }
    }

    public List<Map<String, Object>> listStudents() throws SQLException {
        return queryRows("""
                SELECT s.id, s.name, s.email, s.roll_number, s.department,
                       s.semester, u.username
                FROM students s JOIN users u ON u.id = s.user_id
                ORDER BY s.id DESC
                """);
    }

    public List<Map<String, Object>> listFaculty() throws SQLException {
        return queryRows("""
                SELECT f.id, f.name, f.email, f.department, u.username
                FROM faculty f JOIN users u ON u.id = f.user_id
                ORDER BY f.id DESC
                """);
    }

    public List<Map<String, Object>> listSubjects() throws SQLException {
        return queryRows("""
                SELECT s.id, s.subject_name, s.subject_code, s.faculty_id,
                       f.name AS faculty_name
                FROM subjects s LEFT JOIN faculty f ON f.id = s.faculty_id
                ORDER BY s.subject_name
                """);
    }

    public List<Map<String, Object>> listExams() throws SQLException {
        return queryRows("""
                SELECT e.id, e.exam_name, e.exam_date, e.duration_minutes,
                       e.total_marks, e.status, s.subject_name
                FROM exams e JOIN subjects s ON s.id = e.subject_id
                ORDER BY e.exam_date DESC
                """);
    }

    public List<Map<String, Object>> listFacultyOptions() throws SQLException {
        return queryRows("SELECT id, name FROM faculty ORDER BY name");
    }

    private List<Map<String, Object>> queryRows(String sql) throws SQLException {
        List<Map<String, Object>> rows = new ArrayList<>();
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            int columns = result.getMetaData().getColumnCount();
            while (result.next()) {
                Map<String, Object> row = new HashMap<>();
                for (int i = 1; i <= columns; i++) {
                    row.put(result.getMetaData().getColumnLabel(i), result.getObject(i));
                }
                rows.add(row);
            }
        }
        return rows;
    }

    public void createStudent(String username, String passwordHash, String name,
                              String email, String rollNumber, String department,
                              int semester) throws SQLException {
        String userSql = """
                INSERT INTO users (username, password_hash, role, active)
                VALUES (?, ?, 'STUDENT', TRUE)
                """;
        String studentSql = """
                INSERT INTO students (user_id, name, email, roll_number, department, semester)
                VALUES (?, ?, ?, ?, ?, ?)
                """;
        try (Connection connection = DBConnection.getConnection()) {
            connection.setAutoCommit(false);
            try {
                long userId = insertUser(connection, userSql, username, passwordHash);
                try (PreparedStatement statement = connection.prepareStatement(studentSql)) {
                    statement.setLong(1, userId);
                    statement.setString(2, name);
                    statement.setString(3, email);
                    statement.setString(4, rollNumber);
                    statement.setString(5, department);
                    statement.setInt(6, semester);
                    statement.executeUpdate();
                }
                connection.commit();
            } catch (SQLException exception) {
                connection.rollback();
                throw exception;
            } finally {
                connection.setAutoCommit(true);
            }
        }
    }

    public void createFaculty(String username, String passwordHash, String name,
                              String email, String department) throws SQLException {
        String userSql = """
                INSERT INTO users (username, password_hash, role, active)
                VALUES (?, ?, 'FACULTY', TRUE)
                """;
        String facultySql = """
                INSERT INTO faculty (user_id, name, email, department)
                VALUES (?, ?, ?, ?)
                """;
        try (Connection connection = DBConnection.getConnection()) {
            connection.setAutoCommit(false);
            try {
                long userId = insertUser(connection, userSql, username, passwordHash);
                try (PreparedStatement statement = connection.prepareStatement(facultySql)) {
                    statement.setLong(1, userId);
                    statement.setString(2, name);
                    statement.setString(3, email);
                    statement.setString(4, department);
                    statement.executeUpdate();
                }
                connection.commit();
            } catch (SQLException exception) {
                connection.rollback();
                throw exception;
            } finally {
                connection.setAutoCommit(true);
            }
        }
    }

    private long insertUser(Connection connection, String sql, String username,
                            String passwordHash) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, username);
            statement.setString(2, passwordHash);
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (!keys.next()) {
                    throw new SQLException("Could not retrieve the new user ID.");
                }
                return keys.getLong(1);
            }
        }
    }

    public void createSubject(String name, String code, Long facultyId) throws SQLException {
        String sql = "INSERT INTO subjects (subject_name, subject_code, faculty_id) VALUES (?, ?, ?)";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, name);
            statement.setString(2, code);
            if (facultyId == null) {
                statement.setNull(3, java.sql.Types.BIGINT);
            } else {
                statement.setLong(3, facultyId);
            }
            statement.executeUpdate();
        }
    }

    public void createExam(String name, long subjectId, LocalDateTime examDate,
                           int durationMinutes, int totalMarks) throws SQLException {
        String sql = """
                INSERT INTO exams (exam_name, subject_id, exam_date, duration_minutes, total_marks, status)
                VALUES (?, ?, ?, ?, ?, 'SCHEDULED')
                """;
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, name);
            statement.setLong(2, subjectId);
            statement.setTimestamp(3, Timestamp.valueOf(examDate));
            statement.setInt(4, durationMinutes);
            statement.setInt(5, totalMarks);
            statement.executeUpdate();
        }
    }

    public void deleteStudent(long id) throws SQLException {
        deleteUserBackedRecord("students", id);
    }

    public void deleteFaculty(long id) throws SQLException {
        deleteUserBackedRecord("faculty", id);
    }

    private void deleteUserBackedRecord(String table, long id) throws SQLException {
        if (!List.of("students", "faculty").contains(table)) {
            throw new IllegalArgumentException("Unsupported table name.");
        }
        String sql = "DELETE FROM users WHERE id = (SELECT user_id FROM " + table + " WHERE id = ?)";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);
            statement.executeUpdate();
        }
    }

    public void deleteSubject(long id) throws SQLException {
        deleteById("subjects", id);
    }

    public void deleteExam(long id) throws SQLException {
        deleteById("exams", id);
    }

    private void deleteById(String table, long id) throws SQLException {
        if (!List.of("subjects", "exams").contains(table)) {
            throw new IllegalArgumentException("Unsupported table name.");
        }
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "DELETE FROM " + table + " WHERE id = ?")) {
            statement.setLong(1, id);
            statement.executeUpdate();
        }
    }

    public record LoginRecord(long id, String username, String passwordHash,
                              String role, boolean active) {
    }
}
