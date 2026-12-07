<%@ page contentType="text/html;charset=UTF-8" %>
<!DOCTYPE html><html lang="en"><head>
<meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1">
<title>Student Dashboard | ExamTrack</title><link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css"></head>
<body><header class="topbar"><a class="brand" href="#">ExamTrack</a><form method="post" action="${pageContext.request.contextPath}/logout"><button class="button outline">Logout</button></form></header>
<main class="container"><p class="eyebrow">STUDENT PORTAL</p><h1>Student dashboard</h1><p class="muted">Welcome, <%= org.springframework.web.util.HtmlUtils.htmlEscape(String.valueOf(session.getAttribute("username"))) %>.</p>
<section class="card-grid"><article class="panel"><h2>My timetable</h2><p>Check upcoming examination dates and duration.</p></article><article class="panel"><h2>Available exams</h2><p>View examinations assigned to you.</p></article><article class="panel"><h2>Exam history</h2><p>Review your previous attempts.</p></article><article class="panel"><h2>My results</h2><p>View results after they are published.</p></article></section></main></body></html>
