<%@ page contentType="text/html;charset=UTF-8" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Initial Setup | ExamTrack</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body class="auth-page">
<main class="auth-card">
    <div class="brand-mark">ET</div>
    <p class="eyebrow">FIRST-TIME SETUP</p>
    <h1>Create administrator</h1>
    <p class="muted">Create the first administrator account for your examination system. This setup page is disabled automatically after the first account is created.</p>

    <% if (request.getAttribute("error") != null) { %>
        <div class="alert error"><%= org.springframework.web.util.HtmlUtils.htmlEscape((String) request.getAttribute("error")) %></div>
    <% } %>

    <form method="post" action="${pageContext.request.contextPath}/setup" class="form-stack"><jsp:include page="/WEB-INF/views/csrf.jsp" />
        <label for="username">Administrator username</label>
        <input id="username" name="username" type="text" autocomplete="username" required minlength="4" maxlength="80" pattern="[A-Za-z0-9._-]+">
        <label for="password">Password (minimum 8 characters)</label>
        <input id="password" name="password" type="password" autocomplete="new-password" required minlength="8">
        <label for="confirmPassword">Confirm password</label>
        <input id="confirmPassword" name="confirmPassword" type="password" autocomplete="new-password" required minlength="8">
        <button class="button primary" type="submit">Create administrator</button>
    </form>
    <p class="footnote"><a href="${pageContext.request.contextPath}/login">Back to sign in</a></p>
</main>
</body>
</html>
