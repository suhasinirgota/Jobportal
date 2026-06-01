<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Apply — JobPortal</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>

<!-- ─── NAVBAR ─────────────────────────────────────────────── -->
<nav class="navbar">
    <a href="${pageContext.request.contextPath}/" class="logo">Job<span>Portal</span></a>
    <ul class="nav-links">
        <li><a href="${pageContext.request.contextPath}/jobs">Browse Jobs</a></li>
        <li><a href="${pageContext.request.contextPath}/seeker/dashboard">Dashboard</a></li>
        <li><a href="${pageContext.request.contextPath}/logout" class="btn-nav">Logout</a></li>
    </ul>
</nav>

<div class="container">
    <div class="form-container" style="max-width:600px;">

        <h2>Submit Application</h2>

        <%-- Show error if something went wrong --%>
        <c:if test="${not empty requestScope.error}">
            <div class="alert alert-error">${requestScope.error}</div>
        </c:if>

        <%-- form posts to ApplicationServlet --%>
        <form action="${pageContext.request.contextPath}/job/apply" method="post">

            <%-- Hidden field — passes jobId to Servlet without showing it --%>
            <%-- Why hidden? User doesn't need to type the job ID,
                 it's already known from the URL parameter --%>
            <input type="hidden" name="jobId" value="${requestScope.jobId}" />

            <%-- Cover letter textarea --%>
            <div class="form-group">
                <label for="coverLetter">Cover Letter</label>
                <textarea id="coverLetter"
                          name="coverLetter"
                          rows="8"
                          placeholder="Tell the recruiter why you're a great fit for this role.
Include your relevant skills, experience, and why you want this job..."
                          required></textarea>
                <%-- Character counter — shows good UX thinking --%>
                <small style="color:#888; font-size:0.8rem;">
                    Tip: A good cover letter is 150-300 words.
                </small>
            </div>

            <%-- Reminder of what they're applying for --%>
            <div style="background:#f8f9fa; padding:1rem; border-radius:8px;
                        margin-bottom:1.2rem; font-size:0.9rem; color:#555;">
                <strong>Before you submit:</strong>
                <ul style="margin-top:0.5rem; padding-left:1.2rem;">
                    <li>Make sure your cover letter is professional</li>
                    <li>Check for spelling mistakes</li>
                    <li>You cannot edit or withdraw after submitting</li>
                </ul>
            </div>

            <div style="display:flex; gap:1rem;">
                <%-- Cancel button — goes back to job detail page --%>
                <a href="${pageContext.request.contextPath}/job/view?id=${requestScope.jobId}"
                   class="btn btn-secondary" style="flex:1; text-align:center;">
                    Cancel
                </a>
                <button type="submit" class="btn btn-primary" style="flex:2;">
                    Submit Application
                </button>
            </div>

        </form>

    </div>
</div>

<!-- ─── FOOTER ─────────────────────────────────────────────── -->
<footer>
    <p>&copy; 2024 JobPortal. Built with Java Servlets + JSP + MySQL.</p>
</footer>

</body>
</html>