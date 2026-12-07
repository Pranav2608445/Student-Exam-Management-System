<%@ page contentType="text/html;charset=UTF-8" %>
<!DOCTYPE html><html lang="en"><head>
<meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1">
<title>Admin Dashboard | ExamTrack</title><link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css"></head>
<body><header class="topbar"><a class="brand" href="#">ExamTrack</a><form method="post" action="${pageContext.request.contextPath}/logout"><button class="button outline">Logout</button></form></header>
<main class="container"><p class="eyebrow">ADMINISTRATION</p><h1>Admin dashboard</h1><p class="muted">Welcome, <%= org.springframework.web.util.HtmlUtils.htmlEscape(String.valueOf(session.getAttribute("username"))) %>.</p>
<section class="card-grid"><article class="panel"><h2>Students</h2><p>Manage student accounts and academic details.</p><span class="coming">Management module next</span></article>
<article class="panel"><h2>Faculty</h2><p>Maintain faculty profiles and assignments.</p><span class="coming">Management module next</span></article>
<article class="panel"><h2>Subjects</h2><p>Organize subjects and faculty allocations.</p><span class="coming">Management module next</span></article>
<article class="panel"><h2>Examinations</h2><p>Create schedules and publish student results.</p><span class="coming">Management module next</span></article></section></main></body></html>
