<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html><html lang="en"><head><meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1"><title>Online Examination | ExamTrack</title><link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css"></head><body class="exam-page">
<header class="topbar"><a class="brand" href="${pageContext.request.contextPath}/student">ExamTrack</a><div class="timer-box">Time remaining <strong id="examTimer" data-deadline="<c:out value='${deadline}'/>">--:--</strong></div></header>
<main class="container exam-container"><p class="eyebrow">ONLINE EXAMINATION</p><h1>Answer the questions</h1><p class="muted">Choose one option for each question. Unanswered questions receive zero marks. The server checks the deadline when your submission is received.</p>
<form id="examForm" method="post" action="${pageContext.request.contextPath}/student/exam/submit"><jsp:include page="/WEB-INF/views/csrf.jsp" /><input type="hidden" name="examId" value="<c:out value='${examId}'/>">
<c:forEach var="question" items="${questions}" varStatus="loop"><article class="question-card"><div class="question-title"><span>Question <c:out value="${loop.count}"/></span><span><c:out value="${question.marks}"/> marks</span></div><h2><c:out value="${question.question_text}"/></h2><div class="option-list">
<label class="exam-option"><input type="radio" name="answer_<c:out value='${question.id}'/>" value="A"><span><b>A.</b> <c:out value="${question.option_a}"/></span></label>
<label class="exam-option"><input type="radio" name="answer_<c:out value='${question.id}'/>" value="B"><span><b>B.</b> <c:out value="${question.option_b}"/></span></label>
<label class="exam-option"><input type="radio" name="answer_<c:out value='${question.id}'/>" value="C"><span><b>C.</b> <c:out value="${question.option_c}"/></span></label>
<label class="exam-option"><input type="radio" name="answer_<c:out value='${question.id}'/>" value="D"><span><b>D.</b> <c:out value="${question.option_d}"/></span></label>
</div></article></c:forEach>
<c:if test="${empty questions}"><div class="notice error">No questions have been added to this examination. Contact your faculty member.</div></c:if>
<div class="submit-row"><a class="button outline" href="${pageContext.request.contextPath}/student">Exit exam</a><button id="submitExam" class="button primary" type="submit" <c:if test="${empty questions}">disabled</c:if>>Submit examination</button></div></form></main>
<script src="${pageContext.request.contextPath}/js/script.js"></script></body></html>