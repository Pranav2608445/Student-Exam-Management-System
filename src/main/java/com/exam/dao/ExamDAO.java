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


    public List<Map<String, Object>> listFacultySubjects(long userId) throws SQLException {
        String sql = """
                SELECT s.id, s.subject_name, s.subject_code
                FROM subjects s JOIN faculty f ON f.id = s.faculty_id
                WHERE f.user_id = ? ORDER BY s.subject_name
                """;
        return queryRows(sql, userId);
    }

    public List<Map<String, Object>> listFacultyExams(long userId) throws SQLException {
        String sql = """
                SELECT e.id, e.exam_name, e.exam_date, e.duration_minutes,
                       e.total_marks, e.status, s.subject_name,
                       COUNT(q.id) AS question_count
                FROM exams e
                JOIN subjects s ON s.id = e.subject_id
                JOIN faculty f ON f.id = s.faculty_id
                LEFT JOIN questions q ON q.exam_id = e.id
                WHERE f.user_id = ?
                GROUP BY e.id, e.exam_name, e.exam_date, e.duration_minutes,
                         e.total_marks, e.status, s.subject_name
                ORDER BY e.exam_date DESC
                """;
        return queryRows(sql, userId);
    }

    private List<Map<String, Object>> queryRows(String sql, long parameter) throws SQLException {
        List<Map<String, Object>> rows = new ArrayList<>();
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, parameter);
            try (ResultSet result = statement.executeQuery()) {
                int columns = result.getMetaData().getColumnCount();
                while (result.next()) {
                    Map<String, Object> row = new HashMap<>();
                    for (int i = 1; i <= columns; i++) {
                        row.put(result.getMetaData().getColumnLabel(i), result.getObject(i));
                    }
                    rows.add(row);
                }
            }
        }
        return rows;
    }

    public boolean facultyOwnsExam(long userId, long examId) throws SQLException {
        String sql = """
                SELECT 1 FROM exams e
                JOIN subjects s ON s.id = e.subject_id
                JOIN faculty f ON f.id = s.faculty_id
                WHERE e.id = ? AND f.user_id = ?
                LIMIT 1
                """;
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, examId);
            statement.setLong(2, userId);
            try (ResultSet result = statement.executeQuery()) {
                return result.next();
            }
        }
    }

    public void createQuestion(long facultyUserId, long examId, String questionText,
                               String optionA, String optionB, String optionC,
                               String optionD, String correctAnswer, int marks) throws SQLException {
        if (!facultyOwnsExam(facultyUserId, examId)) {
            throw new SQLException("You are not assigned to this examination.");
        }
        if (marks < 1) {
            throw new SQLException("Question marks must be positive.");
        }

        String totalSql = """
                SELECT e.total_marks, COALESCE(SUM(q.marks), 0) AS used_marks
                FROM exams e LEFT JOIN questions q ON q.exam_id = e.id
                WHERE e.id = ? GROUP BY e.id, e.total_marks
                """;
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement total = connection.prepareStatement(totalSql)) {
            total.setLong(1, examId);
            try (ResultSet result = total.executeQuery()) {
                if (!result.next() || result.getInt("used_marks") + marks > result.getInt("total_marks")) {
                    throw new SQLException("Question marks exceed the examination's remaining marks.");
                }
            }
        }

        String sql = """
                INSERT INTO questions
                    (exam_id, question_text, option_a, option_b, option_c, option_d, correct_answer, marks)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                """;
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, examId);
            statement.setString(2, questionText);
            statement.setString(3, optionA);
            statement.setString(4, optionB);
            statement.setString(5, optionC);
            statement.setString(6, optionD);
            statement.setString(7, correctAnswer);
            statement.setInt(8, marks);
            statement.executeUpdate();
        }
    }

    public List<Map<String, Object>> listStudentExams(long userId) throws SQLException {
        String sql = """
                SELECT e.id, e.exam_name, e.exam_date, e.duration_minutes,
                       e.total_marks, e.status, s.subject_name,
                       a.status AS attempt_status
                FROM students st
                CROSS JOIN exams e
                JOIN subjects s ON s.id = e.subject_id
                LEFT JOIN exam_attempts a ON a.exam_id = e.id AND a.student_id = st.id
                WHERE st.user_id = ? AND e.status IN ('SCHEDULED', 'COMPLETED', 'PUBLISHED')
                ORDER BY e.exam_date DESC
                """;
        return queryRows(sql, userId);
    }

    public List<Map<String, Object>> listStudentResults(long userId) throws SQLException {
        String sql = """
                SELECT r.id, r.obtained_marks, r.total_marks, r.percentage, r.grade,
                       e.exam_name, s.subject_name, r.published_at
                FROM results r
                JOIN students st ON st.id = r.student_id
                JOIN exams e ON e.id = r.exam_id
                JOIN subjects s ON s.id = e.subject_id
                WHERE st.user_id = ? AND r.publication_status = 'PUBLISHED'
                ORDER BY r.published_at DESC
                """;
        return queryRows(sql, userId);
    }

    public AttemptInfo startOrResumeExam(long userId, long examId) throws SQLException {
        String studentSql = "SELECT id FROM students WHERE user_id = ?";
        String examSql = """
                SELECT exam_date, duration_minutes, status
                FROM exams WHERE id = ?
                """;
        try (Connection connection = DBConnection.getConnection()) {
            long studentId;
            try (PreparedStatement student = connection.prepareStatement(studentSql)) {
                student.setLong(1, userId);
                try (ResultSet result = student.executeQuery()) {
                    if (!result.next()) return null;
                    studentId = result.getLong(1);
                }
            }

            try (PreparedStatement exam = connection.prepareStatement(examSql)) {
                exam.setLong(1, examId);
                try (ResultSet result = exam.executeQuery()) {
                    if (!result.next() || !"SCHEDULED".equals(result.getString("status"))) return null;
                    LocalDateTime start = result.getTimestamp("exam_date").toLocalDateTime();
                    int duration = result.getInt("duration_minutes");
                    LocalDateTime end = start.plusMinutes(duration);
                    LocalDateTime now = LocalDateTime.now();
                    if (now.isBefore(start) || now.isAfter(end)) return null;

                    String attemptSql = """
                            SELECT id, started_at, status FROM exam_attempts
                            WHERE student_id = ? AND exam_id = ?
                            """;
                    try (PreparedStatement attempt = connection.prepareStatement(attemptSql)) {
                        attempt.setLong(1, studentId);
                        attempt.setLong(2, examId);
                        try (ResultSet existing = attempt.executeQuery()) {
                            if (existing.next()) {
                                if (!"IN_PROGRESS".equals(existing.getString("status"))) return null;
                                LocalDateTime startedAt = existing.getTimestamp("started_at").toLocalDateTime();
                                LocalDateTime deadline = startedAt.plusMinutes(duration);
                                if (end.isBefore(deadline)) deadline = end;
                                return new AttemptInfo(existing.getLong("id"), examId, startedAt,
                                        deadline, duration);
                            }
                        }
                    }

                    String insertSql = """
                            INSERT INTO exam_attempts (student_id, exam_id, started_at, status)
                            VALUES (?, ?, ?, 'IN_PROGRESS')
                            """;
                    try (PreparedStatement insert = connection.prepareStatement(
                            insertSql, Statement.RETURN_GENERATED_KEYS)) {
                        insert.setLong(1, studentId);
                        insert.setLong(2, examId);
                        insert.setTimestamp(3, Timestamp.valueOf(now));
                        insert.executeUpdate();
                        try (ResultSet keys = insert.getGeneratedKeys()) {
                            if (!keys.next()) throw new SQLException("Could not create examination attempt.");
                            return new AttemptInfo(keys.getLong(1), examId, now, end, duration);
                        }
                    }
                }
            }
        }
    }


    public AttemptInfo findActiveAttempt(long userId, long examId) throws SQLException {
        String sql = """
                SELECT a.id, a.started_at, e.duration_minutes, e.exam_date
                FROM exam_attempts a
                JOIN students st ON st.id = a.student_id
                JOIN exams e ON e.id = a.exam_id
                WHERE st.user_id = ? AND a.exam_id = ? AND a.status = 'IN_PROGRESS'
                """;
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, userId);
            statement.setLong(2, examId);
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) return null;
                LocalDateTime started = result.getTimestamp("started_at").toLocalDateTime();
                LocalDateTime scheduledEnd = result.getTimestamp("exam_date").toLocalDateTime()
                        .plusMinutes(result.getInt("duration_minutes"));
                int duration = result.getInt("duration_minutes");
                LocalDateTime deadline = started.plusMinutes(duration);
                if (scheduledEnd.isBefore(deadline)) deadline = scheduledEnd;
                return new AttemptInfo(result.getLong("id"), examId, started, deadline, duration);
            }
        }
    }

    public List<Map<String, Object>> listExamQuestions(long examId) throws SQLException {
        String sql = """
                SELECT id, question_text, option_a, option_b, option_c, option_d, marks
                FROM questions WHERE exam_id = ? ORDER BY id
                """;
        return queryRows(sql, examId);
    }

    public void submitMcqAnswers(long userId, long examId, Map<Long, String> submittedAnswers)
            throws SQLException {
        String studentSql = "SELECT id FROM students WHERE user_id = ?";
        String attemptSql = """
                SELECT a.id, a.started_at, a.status, e.exam_date,
                       e.duration_minutes, e.total_marks
                FROM exam_attempts a JOIN exams e ON e.id = a.exam_id
                WHERE a.student_id = ? AND a.exam_id = ?
                """;
        String questionSql = "SELECT id FROM questions WHERE exam_id = ? ORDER BY id";
        String saveSql = """
                INSERT INTO answers (student_id, exam_id, question_id, selected_answer)
                VALUES (?, ?, ?, ?)
                ON DUPLICATE KEY UPDATE selected_answer = VALUES(selected_answer)
                """;
        try (Connection connection = DBConnection.getConnection()) {
            connection.setAutoCommit(false);
            try {
                long studentId;
                try (PreparedStatement student = connection.prepareStatement(studentSql)) {
                    student.setLong(1, userId);
                    try (ResultSet result = student.executeQuery()) {
                        if (!result.next()) throw new SQLException("Student profile was not found.");
                        studentId = result.getLong(1);
                    }
                }

                LocalDateTime startedAt;
                int duration;
                int totalMarks;
                LocalDateTime scheduledEnd;
                try (PreparedStatement attempt = connection.prepareStatement(attemptSql)) {
                    attempt.setLong(1, studentId);
                    attempt.setLong(2, examId);
                    try (ResultSet result = attempt.executeQuery()) {
                        if (!result.next() || !"IN_PROGRESS".equals(result.getString("status"))) {
                            throw new SQLException("No active examination attempt was found.");
                        }
                        startedAt = result.getTimestamp("started_at").toLocalDateTime();
                        duration = result.getInt("duration_minutes");
                        scheduledEnd = result.getTimestamp("exam_date").toLocalDateTime()
                                .plusMinutes(duration);
                        totalMarks = result.getInt("total_marks");
                    }
                }

                // Server time is authoritative. Submissions arriving after the time limit are blank.
                LocalDateTime deadline = startedAt.plusMinutes(duration);
                if (scheduledEnd.isBefore(deadline)) deadline = scheduledEnd;
                boolean expired = LocalDateTime.now().isAfter(deadline);
                try (PreparedStatement questions = connection.prepareStatement(questionSql);
                     PreparedStatement save = connection.prepareStatement(saveSql)) {
                    questions.setLong(1, examId);
                    try (ResultSet result = questions.executeQuery()) {
                        while (result.next()) {
                            long questionId = result.getLong(1);
                            String choice = expired ? null : submittedAnswers.get(questionId);
                            if (choice != null && !choice.matches("[ABCD]")) choice = null;
                            save.setLong(1, studentId);
                            save.setLong(2, examId);
                            save.setLong(3, questionId);
                            if (choice == null) save.setNull(4, java.sql.Types.CHAR);
                            else save.setString(4, choice);
                            save.addBatch();
                        }
                    }
                    save.executeBatch();
                }

                String scoreSql = """
                        SELECT COALESCE(SUM(CASE WHEN a.selected_answer = q.correct_answer
                            THEN q.marks ELSE 0 END), 0) AS obtained
                        FROM questions q
                        LEFT JOIN answers a ON a.question_id = q.id
                            AND a.student_id = ? AND a.exam_id = ?
                        WHERE q.exam_id = ?
                        """;
                double obtained;
                try (PreparedStatement score = connection.prepareStatement(scoreSql)) {
                    score.setLong(1, studentId);
                    score.setLong(2, examId);
                    score.setLong(3, examId);
                    try (ResultSet result = score.executeQuery()) {
                        result.next();
                        obtained = result.getDouble("obtained");
                    }
                }
                double percentage = totalMarks == 0 ? 0 : (obtained * 100.0 / totalMarks);
                if (percentage > 100) percentage = 100;
                String grade = percentage >= 90 ? "A+" : percentage >= 80 ? "A"
                        : percentage >= 70 ? "B+" : percentage >= 60 ? "B"
                        : percentage >= 50 ? "C" : percentage >= 40 ? "D" : "F";

                String resultSql = """
                        INSERT INTO results
                            (student_id, exam_id, obtained_marks, total_marks, percentage, grade, publication_status)
                        VALUES (?, ?, ?, ?, ?, ?, 'DRAFT')
                        ON DUPLICATE KEY UPDATE obtained_marks = VALUES(obtained_marks),
                            total_marks = VALUES(total_marks), percentage = VALUES(percentage),
                            grade = VALUES(grade), publication_status = 'DRAFT', published_at = NULL
                        """;
                try (PreparedStatement saveResult = connection.prepareStatement(resultSql)) {
                    saveResult.setLong(1, studentId);
                    saveResult.setLong(2, examId);
                    saveResult.setDouble(3, obtained);
                    saveResult.setInt(4, totalMarks);
                    saveResult.setDouble(5, percentage);
                    saveResult.setString(6, grade);
                    saveResult.executeUpdate();
                }

                try (PreparedStatement updateAttempt = connection.prepareStatement(
                        "UPDATE exam_attempts SET status = 'EVALUATED', submitted_at = NOW() WHERE student_id = ? AND exam_id = ?")) {
                    updateAttempt.setLong(1, studentId);
                    updateAttempt.setLong(2, examId);
                    updateAttempt.executeUpdate();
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

    public List<Map<String, Object>> listResultsForAdmin() throws SQLException {
        String sql = """
                SELECT r.id, st.name AS student_name, st.roll_number,
                       e.exam_name, s.subject_name, r.obtained_marks,
                       r.total_marks, r.percentage, r.grade, r.publication_status
                FROM results r
                JOIN students st ON st.id = r.student_id
                JOIN exams e ON e.id = r.exam_id
                JOIN subjects s ON s.id = e.subject_id
                ORDER BY r.id DESC
                """;
        return queryRows(sql);
    }

    public void publishResult(long resultId) throws SQLException {
        String sql = """
                UPDATE results SET publication_status = 'PUBLISHED', published_at = NOW()
                WHERE id = ? AND publication_status = 'DRAFT'
                """;
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, resultId);
            statement.executeUpdate();
        }
    }

    public record AttemptInfo(long id, long examId, LocalDateTime startedAt,
                              LocalDateTime deadline, int durationMinutes) {
    }

    public record LoginRecord(long id, String username, String passwordHash,
                              String role, boolean active) {
    }
}
