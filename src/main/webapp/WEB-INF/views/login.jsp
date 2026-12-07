<%@ page contentType="text/html;charset=UTF-8" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Login | ExamTrack</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body class="auth-page">
<main class="auth-card">
    <div class="brand-mark">ET</div>
    <p class="eyebrow">STUDENT EXAM MANAGEMENT</p>
    <h1>Welcome back</h1>
    <p class="muted">Sign in to continue to your dashboard.</p>

    <% if (request.getAttribute("error") != null) { %>
        <div class="alert error"><%= org.springframework.web.util.HtmlUtils.htmlEscape((String) request.getAttribute("error")) %></div>
    <% } %>

    <form method="post" action="${pageContext.request.contextPath}/login" class="form-stack"><jsp:include page="/WEB-INF/views/csrf.jsp" />
        <label for="username">Username</label>
        <input id="username" name="username" type="text" autocomplete="username" required maxlength="80">
        <label for="password">Password</label>
        <input id="password" name="password" type="password" autocomplete="current-password" required>
        <button class="button primary" type="submit">Sign in</button>
    </form>
    <p class="footnote">First time using ExamTrack? <a href="${pageContext.request.contextPath}/setup">Create the first administrator</a>.</p>
</main>
</body>
</html>
