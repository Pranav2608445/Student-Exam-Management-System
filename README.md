# Student Exam Management System

A simple Java web application for managing students, faculty, subjects, examinations and results.

## Technology stack

- Java 21
- Spring MVC 5.3
- JSP and Servlets (Tomcat 9 / `javax.servlet`)
- JDBC and MySQL 8
- Maven WAR packaging
- HTML, CSS and JavaScript

**No Spring Boot, Hibernate or JPA is used.** Database access is performed with JDBC `PreparedStatement`.

## Current implementation

- Maven WAR project setup.
- Spring MVC configuration using Java configuration and Servlet 4.0.
- JDBC connection helper.
- Initial MySQL schema for users, students, faculty, subjects, exams, questions, exam attempts, answers and results.
- Role-based login routing for Admin, Faculty and Student.
- BCrypt password verification.
- Starter dashboards and responsive styling.

The administration CRUD screens, question management, exam-taking and result workflows are the next implementation tasks.

## Prerequisites

1. JDK 21.
2. Maven 3.9 or later.
3. MySQL 8.
4. Apache Tomcat 9.

## Database setup

Run `database.sql` from MySQL Workbench or the MySQL CLI:

```sql
SOURCE /path/to/Student-Exam-Management-System/database.sql;
```

## Configure database connection

The application reads these environment variables:

- `DB_URL` (optional; defaults to localhost:3306/student_exam_db)
- `DB_USER` (defaults to root)
- `DB_PASSWORD` (defaults to empty)

Example PowerShell session:

```powershell
$env:DB_URL = "jdbc:mysql://localhost:3306/student_exam_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Kolkata"
$env:DB_USER = "root"
$env:DB_PASSWORD = "your_mysql_password"
```

Do not commit real credentials to GitHub.

## Build

From the repository root:

```bash
mvn clean package
```

The WAR file is generated at:

```
target/StudentExamManagement.war
```

Copy the WAR into Tomcat 9's `webapps` directory, start Tomcat, then open:

```
http://localhost:8080/StudentExamManagement/
```

## Initial administrator setup

1. Start MySQL and run `database.sql`.
2. Configure the database environment variables.
3. Build and deploy the WAR to Tomcat 9.
4. Open `http://localhost:8080/StudentExamManagement/setup`.
5. Create the first administrator account with a username and password of at least 8 characters.
6. You will be signed in and redirected to the Admin dashboard.

The setup page is available only while the `users` table is empty. Passwords are stored as BCrypt hashes; the application never stores a plain-text password. After the first account is created, the setup page redirects to the login screen.

## Project structure

```
src/main/java/com/exam/
  config/       Spring MVC configuration
  controller/   Request handling
  dao/          JDBC queries
  model/        Simple Java model classes
  DBConnection.java

src/main/webapp/
  WEB-INF/views/ JSP pages
  css/            Stylesheets
  js/             Browser scripts
```

## Security notes

- Passwords are stored as BCrypt hashes.
- SQL calls use prepared statements.
- Role checks are enforced server-side on the initial dashboards.
- Correct MCQ answers must never be sent to student-facing pages.
- Exam deadlines must be checked on the server, not only in JavaScript.
- Configure a strong database password and use HTTPS before deployment.
