-- Student Exam Management System
-- Run this script in MySQL 8 before starting the application.
CREATE DATABASE IF NOT EXISTS student_exam_db
    CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE student_exam_db;

CREATE TABLE IF NOT EXISTS users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(80) NOT NULL UNIQUE,
    password_hash VARCHAR(100) NOT NULL,
    role ENUM('ADMIN', 'FACULTY', 'STUDENT') NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS students (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL UNIQUE,
    name VARCHAR(120) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    roll_number VARCHAR(40) NOT NULL UNIQUE,
    department VARCHAR(100),
    semester INT,
    CONSTRAINT fk_students_user FOREIGN KEY (user_id) REFERENCES users(id)
        ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS faculty (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL UNIQUE,
    name VARCHAR(120) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    department VARCHAR(100),
    CONSTRAINT fk_faculty_user FOREIGN KEY (user_id) REFERENCES users(id)
        ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS subjects (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    subject_name VARCHAR(120) NOT NULL,
    subject_code VARCHAR(30) NOT NULL UNIQUE,
    faculty_id BIGINT NULL,
    CONSTRAINT fk_subject_faculty FOREIGN KEY (faculty_id) REFERENCES faculty(id)
        ON DELETE SET NULL
);

CREATE TABLE IF NOT EXISTS exams (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    exam_name VARCHAR(150) NOT NULL,
    subject_id BIGINT NOT NULL,
    exam_date DATETIME NOT NULL,
    duration_minutes INT NOT NULL,
    total_marks INT NOT NULL,
    status ENUM('DRAFT', 'SCHEDULED', 'COMPLETED', 'PUBLISHED') NOT NULL DEFAULT 'DRAFT',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_exam_subject FOREIGN KEY (subject_id) REFERENCES subjects(id),
    CONSTRAINT chk_exam_duration CHECK (duration_minutes > 0),
    CONSTRAINT chk_exam_marks CHECK (total_marks > 0),
    INDEX idx_exams_date (exam_date)
);

CREATE TABLE IF NOT EXISTS questions (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    exam_id BIGINT NOT NULL,
    question_text TEXT NOT NULL,
    option_a VARCHAR(500) NOT NULL,
    option_b VARCHAR(500) NOT NULL,
    option_c VARCHAR(500) NOT NULL,
    option_d VARCHAR(500) NOT NULL,
    -- Keep correct answers private: never expose this field in student-facing queries.
    correct_answer ENUM('A', 'B', 'C', 'D') NOT NULL,
    marks INT NOT NULL DEFAULT 1,
    CONSTRAINT fk_question_exam FOREIGN KEY (exam_id) REFERENCES exams(id)
        ON DELETE CASCADE,
    CONSTRAINT chk_question_marks CHECK (marks > 0)
);

CREATE TABLE IF NOT EXISTS answers (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    student_id BIGINT NOT NULL,
    exam_id BIGINT NOT NULL,
    question_id BIGINT NOT NULL,
    selected_answer ENUM('A', 'B', 'C', 'D') NULL,
    submitted_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_answer_student FOREIGN KEY (student_id) REFERENCES students(id),
    CONSTRAINT fk_answer_exam FOREIGN KEY (exam_id) REFERENCES exams(id),
    CONSTRAINT fk_answer_question FOREIGN KEY (question_id) REFERENCES questions(id),
    CONSTRAINT uq_student_exam_question UNIQUE (student_id, exam_id, question_id)
);

CREATE TABLE IF NOT EXISTS exam_attempts (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    student_id BIGINT NOT NULL,
    exam_id BIGINT NOT NULL,
    started_at DATETIME NOT NULL,
    submitted_at DATETIME NULL,
    status ENUM('IN_PROGRESS', 'SUBMITTED', 'EVALUATED') NOT NULL DEFAULT 'IN_PROGRESS',
    CONSTRAINT fk_attempt_student FOREIGN KEY (student_id) REFERENCES students(id),
    CONSTRAINT fk_attempt_exam FOREIGN KEY (exam_id) REFERENCES exams(id),
    CONSTRAINT uq_student_exam_attempt UNIQUE (student_id, exam_id)
);

CREATE TABLE IF NOT EXISTS results (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    student_id BIGINT NOT NULL,
    exam_id BIGINT NOT NULL,
    obtained_marks DECIMAL(7,2) NOT NULL DEFAULT 0,
    total_marks DECIMAL(7,2) NOT NULL,
    percentage DECIMAL(5,2) NOT NULL DEFAULT 0,
    grade VARCHAR(5),
    publication_status ENUM('DRAFT', 'PUBLISHED') NOT NULL DEFAULT 'DRAFT',
    published_at DATETIME NULL,
    CONSTRAINT fk_result_student FOREIGN KEY (student_id) REFERENCES students(id),
    CONSTRAINT fk_result_exam FOREIGN KEY (exam_id) REFERENCES exams(id),
    CONSTRAINT uq_student_exam_result UNIQUE (student_id, exam_id)
);

-- Demo users are intentionally not inserted here because passwords must be
-- generated with BCrypt by the application's setup utility.
