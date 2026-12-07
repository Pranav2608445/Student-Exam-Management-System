<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Admin Dashboard | ExamTrack</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<header class="topbar">
    <a class="brand" href="${pageContext.request.contextPath}/admin">ExamTrack</a>
    <div class="topbar-right">
        <span class="role-label">Administrator</span>
        <form method="post" action="${pageContext.request.contextPath}/logout"><jsp:include page="/WEB-INF/views/csrf.jsp" />
            <button class="button outline" type="submit">Logout</button>
        </form>
    </div>
</header>

<main class="container">
    <p class="eyebrow">ADMINISTRATION</p>
    <h1>Admin dashboard</h1>
    <p class="muted">Welcome, <c:out value="${sessionScope.username}"/>. Manage users, subjects and examination schedules from here.</p>

    <c:if test="${not empty success}"><div class="notice success"><c:out value="${success}"/></div></c:if>
    <c:if test="${not empty error}"><div class="notice error"><c:out value="${error}"/></div></c:if>

    <section class="stats-grid">
        <article class="stat-card"><span>Students</span><strong><c:out value="${studentCount}"/></strong></article>
        <article class="stat-card"><span>Faculty</span><strong><c:out value="${facultyCount}"/></strong></article>
        <article class="stat-card"><span>Subjects</span><strong><c:out value="${subjectCount}"/></strong></article>
        <article class="stat-card"><span>Examinations</span><strong><c:out value="${examCount}"/></strong></article>
    </section>

    <section class="admin-section">
        <div class="section-heading"><div><p class="eyebrow">USER MANAGEMENT</p><h2>Students</h2></div></div>
        <form class="admin-form" method="post" action="${pageContext.request.contextPath}/admin/students"><jsp:include page="/WEB-INF/views/csrf.jsp" />
            <div class="field"><label>Name</label><input name="name" required maxlength="120"></div>
            <div class="field"><label>Email</label><input name="email" type="email" required maxlength="150"></div>
            <div class="field"><label>Roll number</label><input name="rollNumber" required maxlength="40"></div>
            <div class="field"><label>Username</label><input name="username" required minlength="4" maxlength="80"></div>
            <div class="field"><label>Temporary password</label><input name="password" type="password" required minlength="8"></div>
            <div class="field"><label>Department</label><input name="department" maxlength="100"></div>
            <div class="field"><label>Semester</label><input name="semester" type="number" min="1" max="12" required></div>
            <button class="button primary form-action" type="submit">Add student</button>
        </form>
        <div class="table-wrap"><table><thead><tr><th>Name</th><th>Roll number</th><th>Email</th><th>Department</th><th>Semester</th><th></th></tr></thead><tbody>
        <c:forEach var="student" items="${students}">
            <tr><td><c:out value="${student.name}"/></td><td><c:out value="${student.roll_number}"/></td><td><c:out value="${student.email}"/></td><td><c:out value="${student.department}"/></td><td><c:out value="${student.semester}"/></td><td><form method="post" action="${pageContext.request.contextPath}/admin/students/delete" onsubmit="return confirm('Remove this student account?');"><jsp:include page="/WEB-INF/views/csrf.jsp" /><input type="hidden" name="id" value="<c:out value='${student.id}'/>"><button class="button danger small" type="submit">Delete</button></form></td></tr>
        </c:forEach>
        <c:if test="${empty students}"><tr><td colspan="6" class="empty">No students added yet.</td></tr></c:if>
        </tbody></table></div>
    </section>

    <section class="admin-section">
        <div class="section-heading"><div><p class="eyebrow">USER MANAGEMENT</p><h2>Faculty</h2></div></div>
        <form class="admin-form" method="post" action="${pageContext.request.contextPath}/admin/faculty"><jsp:include page="/WEB-INF/views/csrf.jsp" />
            <div class="field"><label>Name</label><input name="name" required maxlength="120"></div>
            <div class="field"><label>Email</label><input name="email" type="email" required maxlength="150"></div>
            <div class="field"><label>Department</label><input name="department" maxlength="100"></div>
            <div class="field"><label>Username</label><input name="username" required minlength="4" maxlength="80"></div>
            <div class="field"><label>Temporary password</label><input name="password" type="password" required minlength="8"></div>
            <button class="button primary form-action" type="submit">Add faculty</button>
        </form>
        <div class="table-wrap"><table><thead><tr><th>Name</th><th>Email</th><th>Department</th><th></th></tr></thead><tbody>
        <c:forEach var="member" items="${faculty}">
            <tr><td><c:out value="${member.name}"/></td><td><c:out value="${member.email}"/></td><td><c:out value="${member.department}"/></td><td><form method="post" action="${pageContext.request.contextPath}/admin/faculty/delete" onsubmit="return confirm('Remove this faculty account?');"><jsp:include page="/WEB-INF/views/csrf.jsp" /><input type="hidden" name="id" value="<c:out value='${member.id}'/>"><button class="button danger small" type="submit">Delete</button></form></td></tr>
        </c:forEach>
        <c:if test="${empty faculty}"><tr><td colspan="4" class="empty">No faculty accounts added yet.</td></tr></c:if>
        </tbody></table></div>
    </section>

    <section class="admin-section">
        <div class="section-heading"><div><p class="eyebrow">ACADEMICS</p><h2>Subjects</h2></div></div>
        <form class="admin-form" method="post" action="${pageContext.request.contextPath}/admin/subjects"><jsp:include page="/WEB-INF/views/csrf.jsp" />
            <div class="field"><label>Subject name</label><input name="subjectName" required maxlength="120"></div>
            <div class="field"><label>Subject code</label><input name="subjectCode" required maxlength="30"></div>
            <div class="field"><label>Assigned faculty</label><select name="facultyId"><option value="">Not assigned</option><c:forEach var="member" items="${facultyOptions}"><option value="<c:out value='${member.id}'/>"><c:out value="${member.name}"/></option></c:forEach></select></div>
            <button class="button primary form-action" type="submit">Add subject</button>
        </form>
        <div class="table-wrap"><table><thead><tr><th>Subject</th><th>Code</th><th>Faculty</th><th></th></tr></thead><tbody>
        <c:forEach var="subject" items="${subjects}">
            <tr><td><c:out value="${subject.subject_name}"/></td><td><c:out value="${subject.subject_code}"/></td><td><c:out value="${subject.faculty_name}"/></td><td><form method="post" action="${pageContext.request.contextPath}/admin/subjects/delete" onsubmit="return confirm('Remove this subject?');"><jsp:include page="/WEB-INF/views/csrf.jsp" /><input type="hidden" name="id" value="<c:out value='${subject.id}'/>"><button class="button danger small" type="submit">Delete</button></form></td></tr>
        </c:forEach>
        <c:if test="${empty subjects}"><tr><td colspan="4" class="empty">No subjects added yet.</td></tr></c:if>
        </tbody></table></div>
    </section>

    <section class="admin-section">
        <div class="section-heading"><div><p class="eyebrow">EXAMINATION MANAGEMENT</p><h2>Schedule examination</h2></div></div>
        <form class="admin-form" method="post" action="${pageContext.request.contextPath}/admin/exams"><jsp:include page="/WEB-INF/views/csrf.jsp" />
            <div class="field"><label>Examination name</label><input name="examName" required maxlength="150"></div>
            <div class="field"><label>Subject</label><select name="subjectId" required><option value="">Select subject</option><c:forEach var="subject" items="${subjects}"><option value="<c:out value='${subject.id}'/>"><c:out value="${subject.subject_name}"/> (<c:out value="${subject.subject_code}"/>)</option></c:forEach></select></div>
            <div class="field"><label>Date and start time</label><input name="examDate" type="datetime-local" required></div>
            <div class="field"><label>Duration (minutes)</label><input name="durationMinutes" type="number" min="1" max="600" required></div>
            <div class="field"><label>Total marks</label><input name="totalMarks" type="number" min="1" required></div>
            <button class="button primary form-action" type="submit">Schedule exam</button>
        </form>
        <div class="table-wrap"><table><thead><tr><th>Examination</th><th>Subject</th><th>Date</th><th>Duration</th><th>Marks</th><th>Status</th><th></th></tr></thead><tbody>
        <c:forEach var="exam" items="${exams}">
            <tr><td><c:out value="${exam.exam_name}"/></td><td><c:out value="${exam.subject_name}"/></td><td><c:out value="${exam.exam_date}"/></td><td><c:out value="${exam.duration_minutes}"/> min</td><td><c:out value="${exam.total_marks}"/></td><td><span class="status"><c:out value="${exam.status}"/></span></td><td><form method="post" action="${pageContext.request.contextPath}/admin/exams/delete" onsubmit="return confirm('Remove this examination and its questions?');"><jsp:include page="/WEB-INF/views/csrf.jsp" /><input type="hidden" name="id" value="<c:out value='${exam.id}'/>"><button class="button danger small" type="submit">Delete</button></form></td></tr>
        </c:forEach>
        <c:if test="${empty exams}"><tr><td colspan="7" class="empty">No examinations scheduled yet.</td></tr></c:if>
        </tbody></table></div>
    </section>

    <section class="admin-section">
        <p class="eyebrow">RESULT MANAGEMENT</p><h2>Review and publish results</h2>
        <div class="table-wrap"><table><thead><tr><th>Student</th><th>Roll number</th><th>Examination</th><th>Subject</th><th>Marks</th><th>Percentage</th><th>Grade</th><th>Status</th><th></th></tr></thead><tbody>
        <c:forEach var="result" items="${results}">
            <tr><td><c:out value="${result.student_name}"/></td><td><c:out value="${result.roll_number}"/></td><td><c:out value="${result.exam_name}"/></td><td><c:out value="${result.subject_name}"/></td><td><c:out value="${result.obtained_marks}"/> / <c:out value="${result.total_marks}"/></td><td><c:out value="${result.percentage}"/>%</td><td><c:out value="${result.grade}"/></td><td><span class="status"><c:out value="${result.publication_status}"/></span></td><td><c:if test="${result.publication_status eq 'DRAFT'}"><form method="post" action="${pageContext.request.contextPath}/admin/results/publish" onsubmit="return confirm('Publish this result to the student?');"><jsp:include page="/WEB-INF/views/csrf.jsp" /><input type="hidden" name="id" value="<c:out value='${result.id}'/>"><button class="button primary small" type="submit">Publish</button></form></c:if></td></tr>
        </c:forEach>
        <c:if test="${empty results}"><tr><td colspan="9" class="empty">No examination results have been submitted yet.</td></tr></c:if>
        </tbody></table></div>
    </section>

</main>
</body>
</html>
