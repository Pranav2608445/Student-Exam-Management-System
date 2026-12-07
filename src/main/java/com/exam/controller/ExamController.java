package com.exam.controller;

import com.exam.dao.ExamDAO;
import com.exam.dao.ExamDAO.LoginRecord;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import java.sql.SQLException;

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

            HttpSession oldSession = request.getSession(false);
            if (oldSession != null) {
                oldSession.invalidate();
            }
            HttpSession session = request.getSession(true);
            session.setAttribute("userId", user.id());
            session.setAttribute("username", user.username());
            session.setAttribute("role", user.role());
            session.setMaxInactiveInterval(30 * 60);

            return redirectForRole(user.role());
        } catch (SQLException exception) {
            model.addAttribute("error", "Unable to connect to the database. Check MySQL settings.");
            return "login";
        }
    }

    @GetMapping("/admin")
    public String admin(HttpSession session) {
        return hasRole(session, "ADMIN") ? "admin" : "redirect:/login";
    }

    @GetMapping("/faculty")
    public String faculty(HttpSession session) {
        return hasRole(session, "FACULTY") ? "faculty" : "redirect:/login";
    }

    @GetMapping("/student")
    public String student(HttpSession session) {
        return hasRole(session, "STUDENT") ? "student" : "redirect:/login";
    }

    @PostMapping("/logout")
    public String logout(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        return "redirect:/login";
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
