<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Post a Job — JobPortal</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>

<!-- ─── NAVBAR ─────────────────────────────────────────────── -->
<nav class="navbar">
    <a href="${pageContext.request.contextPath}/" class="logo">Job<span>Portal</span></a>
    <ul class="nav-links">
        <li><a href="${pageContext.request.contextPath}/jobs">Browse Jobs</a></li>
        <li><a href="${pageContext.request.contextPath}/recruiter/dashboard">Dashboard</a></li>
        <li><a href="${pageContext.request.contextPath}/logout" class="btn-nav">Logout</a></li>
    </ul>
</nav>

<div class="container">
    <div class="form-container" style="max-width:650px;">

        <h2>Post a New Job</h2>

        <%-- Show error if validation failed --%>
        <c:if test="${not empty requestScope.error}">
            <div class="alert alert-error">${requestScope.error}</div>
        </c:if>

        <form action="${pageContext.request.contextPath}/job/post" method="post">

            <div class="form-group">
                <label for="title">Job Title *</label>
                <input type="text"
                       id="title"
                       name="title"
                       placeholder="e.g. Senior Java Developer"
                       required
                       maxlength="100"/>
            </div>

            <div class="form-group">
                <label for="company">Company Name *</label>
                <input type="text"
                       id="company"
                       name="company"
                       placeholder="e.g. Tech Solutions Pvt Ltd"
                       required
                       maxlength="100"/>
            </div>

            <%-- Two fields side by side --%>
            <div style="display:flex; gap:1rem;">
                <div class="form-group" style="flex:1;">
                    <label for="location">Location</label>
                    <input type="text"
                           id="location"
                           name="location"
                           placeholder="e.g. Bangalore, Remote"
                           maxlength="100"/>
                </div>
                <div class="form-group" style="flex:1;">
                    <label for="salaryRange">Salary Range</label>
                    <input type="text"
                           id="salaryRange"
                           name="salaryRange"
                           placeholder="e.g. ₹8L - ₹12L per year"
                           maxlength="50"/>
                </div>
                <div class="form-group">
    <label for="jobType">Job Type</label>
    <select id="jobType" name="jobType">
        <option value="full-time">Full Time</option>
        <option value="part-time">Part Time</option>
        <option value="remote">Remote</option>
        <option value="internship">Internship</option>
        <option value="contract">Contract</option>
    </select>
</div>
            </div>

            <div class="form-group">
                <label for="description">Job Description *</label>
                <%-- Large textarea for full job description --%>
                <textarea id="description"
                          name="description"
                          rows="10"
                          placeholder="Describe the role, responsibilities, requirements, qualifications...

Example:
We are looking for a Java Developer to join our team.

Responsibilities:
- Design and develop Java applications
- Write clean, maintainable code
- Collaborate with the team

Requirements:
- 2+ years Java experience
- Knowledge of Spring Boot
- MySQL experience"
                          required></textarea>
            </div>

            <div style="display:flex; gap:1rem;">
                <a href="${pageContext.request.contextPath}/recruiter/dashboard"
                   class="btn btn-secondary" style="flex:1; text-align:center;">
                    Cancel
                </a>
                <button type="submit" class="btn btn-primary" style="flex:2;">
                    Post Job
                </button>
            </div>

        </form>

    </div>
</div>

<footer>
    <p>&copy; 2024 JobPortal. Built with Java Servlets + JSP + MySQL.</p>
</footer>

</body>
</html>