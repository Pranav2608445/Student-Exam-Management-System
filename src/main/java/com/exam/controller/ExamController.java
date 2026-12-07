package com.exam.controller;

import com.exam.dao.ExamDAO;
import com.exam.dao.ExamDAO.AttemptInfo;
import com.exam.dao.ExamDAO.LoginRecord;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.HashMap;
import java.util.Map;

@Controller
public class ExamController {
    private final ExamDAO examDAO = new ExamDAO();
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @GetMapping({"/", "/login"})
    public String loginPage(HttpSession session) {
        if (session.getAttribute("userId") != null) {
            return redirectForRole((String) session.getAttribute("role"));
        }
        return "login";
    }

    @GetMapping("/setup")
    public String setupPage(Model model) {
        try {
            return examDAO.hasAnyUsers() ? "redirect:/login" : "setup";
        } catch (SQLException exception) {
            model.addAttribute("error", "Unable to connect to the database. Check MySQL settings.");
            return "setup";
        }
    }

    @PostMapping("/setup")
    public String setupAdmin(@RequestParam String username,
                             @RequestParam String password,
                             @RequestParam String confirmPassword,
                             HttpServletRequest request,
                             Model model) {
        String cleanUsername = username == null ? "" : username.trim();
        if (!cleanUsername.matches("[A-Za-z0-9._-]{4,80}")) {
            model.addAttribute("error", "Username must be 4-80 characters and use letters, numbers, dots, underscores or hyphens.");
            return "setup";
        }
        if (password == null || password.length() < 8) {
            model.addAttribute("error", "Password must contain at least 8 characters.");
            return "setup";
        }
        if (!password.equals(confirmPassword)) {
            model.addAttribute("error", "Passwords do not match.");
            return "setup";
        }

        try {
            Long userId = examDAO.createFirstAdmin(cleanUsername, passwordEncoder.encode(password));
            if (userId == null) {
                model.addAttribute("error", "An account already exists. Please sign in.");
                return "setup";
            }
            startSession(request, userId, cleanUsername, "ADMIN");
            return "redirect:/admin";
        } catch (SQLException exception) {
            model.addAttribute("error", "Unable to create the administrator. Check database settings and try again.");
            return "setup";
        }
    }

    @PostMapping("/login")
    public String login(@RequestParam String username,
                        @RequestParam String password,
                        HttpServletRequest request,
                        Model model) {
        String cleanUsername = username == null ? "" : username.trim();
        if (cleanUsername.isEmpty() || password == null || password.isEmpty()) {
            model.addAttribute("error", "Enter both username and password.");
            return "login";
        }

        try {
            LoginRecord user = examDAO.findLoginRecord(cleanUsername);
            if (user == null || !user.active()
                    || !passwordEncoder.matches(password, user.passwordHash())) {
                model.addAttribute("error", "Invalid username or password.");
                return "login";
            }
            startSession(request, user.id(), user.username(), user.role());
            return redirectForRole(user.role());
        } catch (SQLException exception) {
            model.addAttribute("error", "Unable to connect to the database. Check MySQL settings.");
            return "login";
        }
    }

    @GetMapping("/admin")
    public String admin(HttpSession session, Model model) {
        if (!hasRole(session, "ADMIN")) return "redirect:/login";
        try {
            model.addAttribute("students", examDAO.listStudents());
            model.addAttribute("faculty", examDAO.listFaculty());
            model.addAttribute("subjects", examDAO.listSubjects());
            model.addAttribute("exams", examDAO.listExams());
            model.addAttribute("facultyOptions", examDAO.listFacultyOptions());
            model.addAttribute("results", examDAO.listResultsForAdmin());
            model.addAttribute("studentCount", examDAO.count("students"));
            model.addAttribute("facultyCount", examDAO.count("faculty"));
            model.addAttribute("subjectCount", examDAO.count("subjects"));
            model.addAttribute("examCount", examDAO.count("exams"));
        } catch (SQLException exception) {
            model.addAttribute("error", "Unable to load dashboard data. Check the database connection.");
        }
        return "admin";
    }

    @PostMapping("/admin/students")
    public String addStudent(@RequestParam String username,
                             @RequestParam String password,
                             @RequestParam String name,
                             @RequestParam String email,
                             @RequestParam String rollNumber,
                             @RequestParam(required = false) String department,
                             @RequestParam int semester,
                             HttpSession session,
                             RedirectAttributes redirect) {
        if (!hasRole(session, "ADMIN")) return "redirect:/login";
        if (!validNewAccount(username, password) || semester < 1 || semester > 12) {
            redirect.addFlashAttribute("error", "Enter a valid username, password (8+ characters) and semester (1-12).");
            return "redirect:/admin";
        }
        try {
            examDAO.createStudent(username.trim(), passwordEncoder.encode(password),
                    name.trim(), email.trim(), rollNumber.trim(),
                    department == null ? "" : department.trim(), semester);
            redirect.addFlashAttribute("success", "Student account created successfully.");
        } catch (SQLException exception) {
            redirect.addFlashAttribute("error", "Could not add student. Check duplicate username, email or roll number.");
        }
        return "redirect:/admin";
    }

    @PostMapping("/admin/faculty")
    public String addFaculty(@RequestParam String username,
                             @RequestParam String password,
                             @RequestParam String name,
                             @RequestParam String email,
                             @RequestParam(required = false) String department,
                             HttpSession session,
                             RedirectAttributes redirect) {
        if (!hasRole(session, "ADMIN")) return "redirect:/login";
        if (!validNewAccount(username, password)) {
            redirect.addFlashAttribute("error", "Username must contain at least 4 characters and password at least 8.");
            return "redirect:/admin";
        }
        try {
            examDAO.createFaculty(username.trim(), passwordEncoder.encode(password),
                    name.trim(), email.trim(), department == null ? "" : department.trim());
            redirect.addFlashAttribute("success", "Faculty account created successfully.");
        } catch (SQLException exception) {
            redirect.addFlashAttribute("error", "Could not add faculty. Check duplicate username or email.");
        }
        return "redirect:/admin";
    }

    @PostMapping("/admin/subjects")
    public String addSubject(@RequestParam String subjectName,
                             @RequestParam String subjectCode,
                             @RequestParam(required = false) Long facultyId,
                             HttpSession session,
                             RedirectAttributes redirect) {
        if (!hasRole(session, "ADMIN")) return "redirect:/login";
        try {
            examDAO.createSubject(subjectName.trim(), subjectCode.trim(),
                    facultyId == null || facultyId == 0 ? null : facultyId);
            redirect.addFlashAttribute("success", "Subject added successfully.");
        } catch (SQLException exception) {
            redirect.addFlashAttribute("error", "Could not add subject. Check the subject code.");
        }
        return "redirect:/admin";
    }

    @PostMapping("/admin/exams")
    public String addExam(@RequestParam String examName,
                          @RequestParam long subjectId,
                          @RequestParam String examDate,
                          @RequestParam int durationMinutes,
                          @RequestParam int totalMarks,
                          HttpSession session,
                          RedirectAttributes redirect) {
        if (!hasRole(session, "ADMIN")) return "redirect:/login";
        try {
            LocalDateTime scheduledAt = LocalDateTime.parse(examDate);
            if (durationMinutes < 1 || durationMinutes > 600 || totalMarks < 1) {
                redirect.addFlashAttribute("error", "Duration must be 1-600 minutes and marks must be positive.");
                return "redirect:/admin";
            }
            examDAO.createExam(examName.trim(), subjectId, scheduledAt, durationMinutes, totalMarks);
            redirect.addFlashAttribute("success", "Examination scheduled successfully.");
        } catch (DateTimeParseException | SQLException exception) {
            redirect.addFlashAttribute("error", "Could not schedule examination. Check the date and selected subject.");
        }
        return "redirect:/admin";
    }

    @PostMapping("/admin/students/delete")
    public String deleteStudent(@RequestParam long id, HttpSession session,
                                RedirectAttributes redirect) {
        if (!hasRole(session, "ADMIN")) return "redirect:/login";
        try {
            examDAO.deleteStudent(id);
            redirect.addFlashAttribute("success", "Student removed.");
        } catch (SQLException exception) {
            redirect.addFlashAttribute("error", "Could not remove student. Existing examination records may depend on this account.");
        }
        return "redirect:/admin";
    }

    @PostMapping("/admin/faculty/delete")
    public String deleteFaculty(@RequestParam long id, HttpSession session,
                                RedirectAttributes redirect) {
        if (!hasRole(session, "ADMIN")) return "redirect:/login";
        try {
            examDAO.deleteFaculty(id);
            redirect.addFlashAttribute("success", "Faculty member removed.");
        } catch (SQLException exception) {
            redirect.addFlashAttribute("error", "Could not remove faculty member. Existing records may depend on this account.");
        }
        return "redirect:/admin";
    }

    @PostMapping("/admin/subjects/delete")
    public String deleteSubject(@RequestParam long id, HttpSession session,
                                RedirectAttributes redirect) {
        if (!hasRole(session, "ADMIN")) return "redirect:/login";
        try {
            examDAO.deleteSubject(id);
            redirect.addFlashAttribute("success", "Subject removed.");
        } catch (SQLException exception) {
            redirect.addFlashAttribute("error", "Could not remove subject while examinations reference it.");
        }
        return "redirect:/admin";
    }

    @PostMapping("/admin/exams/delete")
    public String deleteExam(@RequestParam long id, HttpSession session,
                             RedirectAttributes redirect) {
        if (!hasRole(session, "ADMIN")) return "redirect:/login";
        try {
            examDAO.deleteExam(id);
            redirect.addFlashAttribute("success", "Examination removed.");
        } catch (SQLException exception) {
            redirect.addFlashAttribute("error", "Could not remove examination.");
        }
        return "redirect:/admin";
    }

    @PostMapping("/admin/results/publish")
    public String publishResult(@RequestParam long id, HttpSession session,
                                RedirectAttributes redirect) {
        if (!hasRole(session, "ADMIN")) return "redirect:/login";
        try {
            examDAO.publishResult(id);
            redirect.addFlashAttribute("success", "Result published.");
        } catch (SQLException exception) {
            redirect.addFlashAttribute("error", "Could not publish result.");
        }
        return "redirect:/admin";
    }

    @GetMapping("/faculty")
    public String faculty(HttpSession session, Model model) {
        if (!hasRole(session, "FACULTY")) return "redirect:/login";
        try {
            long userId = getUserId(session);
            model.addAttribute("subjects", examDAO.listFacultySubjects(userId));
            model.addAttribute("exams", examDAO.listFacultyExams(userId));
        } catch (SQLException exception) {
            model.addAttribute("error", "Unable to load faculty data. Check the database connection.");
        }
        return "faculty";
    }

    @PostMapping("/faculty/questions")
    public String addQuestion(@RequestParam long examId,
                              @RequestParam String questionText,
                              @RequestParam String optionA,
                              @RequestParam String optionB,
                              @RequestParam String optionC,
                              @RequestParam String optionD,
                              @RequestParam String correctAnswer,
                              @RequestParam int marks,
                              HttpSession session,
                              RedirectAttributes redirect) {
        if (!hasRole(session, "FACULTY")) return "redirect:/login";
        if (!correctAnswer.matches("[ABCD]") || questionText.isBlank()
                || optionA.isBlank() || optionB.isBlank() || optionC.isBlank() || optionD.isBlank()) {
            redirect.addFlashAttribute("error", "Complete the question and all four options.");
            return "redirect:/faculty";
        }
        try {
            examDAO.createQuestion(getUserId(session), examId, questionText.trim(),
                    optionA.trim(), optionB.trim(), optionC.trim(), optionD.trim(),
                    correctAnswer, marks);
            redirect.addFlashAttribute("success", "Question added to the examination.");
        } catch (SQLException exception) {
            redirect.addFlashAttribute("error", exception.getMessage());
        }
        return "redirect:/faculty";
    }

    @GetMapping("/student")
    public String student(HttpSession session, Model model) {
        if (!hasRole(session, "STUDENT")) return "redirect:/login";
        try {
            long userId = getUserId(session);
            model.addAttribute("exams", examDAO.listStudentExams(userId));
            model.addAttribute("results", examDAO.listStudentResults(userId));
        } catch (SQLException exception) {
            model.addAttribute("error", "Unable to load student data. Check the database connection.");
        }
        return "student";
    }

    @PostMapping("/student/exam/start")
    public String startExam(@RequestParam long examId, HttpSession session,
                            RedirectAttributes redirect) {
        if (!hasRole(session, "STUDENT")) return "redirect:/login";
        try {
            AttemptInfo attempt = examDAO.startOrResumeExam(getUserId(session), examId);
            if (attempt == null) {
                redirect.addFlashAttribute("error", "This examination is not currently available or has already been submitted.");
                return "redirect:/student";
            }
            return "redirect:/student/exam?examId=" + examId;
        } catch (SQLException exception) {
            redirect.addFlashAttribute("error", "Unable to start examination.");
            return "redirect:/student";
        }
    }

    @GetMapping("/student/exam")
    public String takeExam(@RequestParam long examId, HttpSession session, Model model) {
        if (!hasRole(session, "STUDENT")) return "redirect:/login";
        try {
            AttemptInfo attempt = examDAO.findActiveAttempt(getUserId(session), examId);
            if (attempt == null) return "redirect:/student";
            model.addAttribute("examId", examId);
            model.addAttribute("deadline", attempt.deadline().toString());
            model.addAttribute("questions", examDAO.listExamQuestions(examId));
            return "take-exam";
        } catch (SQLException exception) {
            model.addAttribute("error", "Unable to load the examination.");
            return "student";
        }
    }

    @PostMapping("/student/exam/submit")
    public String submitExam(@RequestParam long examId, HttpServletRequest request,
                             HttpSession session, RedirectAttributes redirect) {
        if (!hasRole(session, "STUDENT")) return "redirect:/login";
        Map<Long, String> answers = new HashMap<>();
        request.getParameterMap().forEach((key, values) -> {
            if (key.startsWith("answer_") && values != null && values.length > 0) {
                try {
                    answers.put(Long.parseLong(key.substring("answer_".length())), values[0]);
                } catch (NumberFormatException ignored) {
                    // Ignore malformed question IDs; the DAO accepts only IDs belonging to this exam.
                }
            }
        });
        try {
            examDAO.submitMcqAnswers(getUserId(session), examId, answers);
            redirect.addFlashAttribute("success", "Examination submitted. Your result will be visible after the admin publishes it.");
        } catch (SQLException exception) {
            redirect.addFlashAttribute("error", "Unable to submit examination. " + exception.getMessage());
        }
        return "redirect:/student";
    }

    @PostMapping("/logout")
    public String logout(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) session.invalidate();
        return "redirect:/login";
    }

    private boolean validNewAccount(String username, String password) {
        return username != null && username.trim().matches("[A-Za-z0-9._-]{4,80}")
                && password != null && password.length() >= 8;
    }

    private long getUserId(HttpSession session) {
        return ((Number) session.getAttribute("userId")).longValue();
    }

    private void startSession(HttpServletRequest request, long userId,
                              String username, String role) {
        HttpSession oldSession = request.getSession(false);
        if (oldSession != null) oldSession.invalidate();
        HttpSession session = request.getSession(true);
        session.setAttribute("userId", userId);
        session.setAttribute("username", username);
        session.setAttribute("role", role);
        session.setMaxInactiveInterval(30 * 60);
    }

    private boolean hasRole(HttpSession session, String expectedRole) {
        return session.getAttribute("userId") != null
                && expectedRole.equals(session.getAttribute("role"));
    }

    private String redirectForRole(String role) {
        return switch (role == null ? "" : role) {
            case "ADMIN" -> "redirect:/admin";
            case "FACULTY" -> "redirect:/faculty";
            case "STUDENT" -> "redirect:/student";
            default -> "redirect:/login";
        };
    }
}
