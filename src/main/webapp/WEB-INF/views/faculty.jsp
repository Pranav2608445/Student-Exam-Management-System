<%@ page contentType="text/html;charset=UTF-8" %>
<!DOCTYPE html><html lang="en"><head>
<meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1">
<title>Faculty Dashboard | ExamTrack</title><link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css"></head>
<body><header class="topbar"><a class="brand" href="#">ExamTrack</a><form method="post" action="${pageContext.request.contextPath}/logout"><button class="button outline">Logout</button></form></header>
<main class="container"><p class="eyebrow">FACULTY PORTAL</p><h1>Faculty dashboard</h1><p class="muted">Welcome, <%= org.springframework.web.util.HtmlUtils.htmlEscape(String.valueOf(session.getAttribute("username"))) %>.</p>
<section class="card-grid"><article class="panel"><h2>My subjects</h2><p>View the subjects assigned to you.</p></article><article class="panel"><h2>Question bank</h2><p>Create and manage examination questions.</p></article><article class="panel"><h2>Examinations</h2><p>Prepare exams and review submissions.</p></article><article class="panel"><h2>Evaluation</h2><p>Review marks and submit them for publication.</p></article></section></main></body></html>
