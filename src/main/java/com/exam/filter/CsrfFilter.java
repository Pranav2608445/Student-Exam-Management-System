package com.exam.filter;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.HexFormat;

/**
 * Small session-based CSRF protection for all POST forms.
 */
public class CsrfFilter implements Filter {
    public static final String SESSION_TOKEN = "csrfToken";
    private final SecureRandom random = new SecureRandom();

    @Override
    public void init(FilterConfig filterConfig) {
        // No configuration required.
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response,
                         FilterChain chain) throws IOException, ServletException {
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;
        String method = httpRequest.getMethod();

        if ("GET".equalsIgnoreCase(method) || "HEAD".equalsIgnoreCase(method)) {
            HttpSession session = httpRequest.getSession(true);
            if (session.getAttribute(SESSION_TOKEN) == null) {
                byte[] bytes = new byte[32];
                random.nextBytes(bytes);
                session.setAttribute(SESSION_TOKEN, HexFormat.of().formatHex(bytes));
            }
        } else if ("POST".equalsIgnoreCase(method)) {
            HttpSession session = httpRequest.getSession(false);
            String expected = session == null ? null
                    : (String) session.getAttribute(SESSION_TOKEN);
            String supplied = httpRequest.getParameter("_csrf");

            if (expected == null || supplied == null
                    || !MessageDigest.isEqual(
                        expected.getBytes(StandardCharsets.UTF_8),
                        supplied.getBytes(StandardCharsets.UTF_8))) {
                httpResponse.sendError(HttpServletResponse.SC_FORBIDDEN,
                        "Your form has expired. Refresh the page and try again.");
                return;
            }
        }

        chain.doFilter(request, response);
    }

    @Override
    public void destroy() {
        // No resources to release.
    }
}
