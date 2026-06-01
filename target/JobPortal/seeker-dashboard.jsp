<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>My Dashboard — JobPortal</title>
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

    <!-- ─── DASHBOARD HEADER ──────────────────────────────── -->
    <div class="dashboard-header">
        <h1>Welcome, ${sessionScope.username}! 👋</h1>
        <p>Track all your job applications from here</p>
    </div>

    <!-- ─── SUCCESS MESSAGE ───────────────────────────────── -->
    <%-- Why sessionScope here? After applying, we redirect — so
         we store the message in session, not request --%>
    <c:if test="${not empty sessionScope.success}">
        <div class="alert alert-success">${sessionScope.success}</div>
        <%-- Clear it so it doesn't show again on refresh --%>
        <c:remove var="success" scope="session"/>
    </c:if>

    <!-- ─── STATS CARDS ───────────────────────────────────── -->
    <div class="stats-grid">

        <div class="stat-card">
            <div class="number">${applications.size()}</div>
            <div class="label">Total Applications</div>
        </div>

        <%-- Count pending applications using JSTL --%>
        <%-- Why c:set with varStatus? Lets us count matching items --%>
        <c:set var="pendingCount" value="0"/>
        <c:forEach var="app" items="${applications}">
            <c:if test="${app.status == 'pending'}">
                <c:set var="pendingCount" value="${pendingCount + 1}"/>
            </c:if>
        </c:forEach>
        <div class="stat-card">
            <div class="number">${pendingCount}</div>
            <div class="label">Pending Review</div>
        </div>

        <c:set var="acceptedCount" value="0"/>
        <c:forEach var="app" items="${applications}">
            <c:if test="${app.status == 'accepted'}">
                <c:set var="acceptedCount" value="${acceptedCount + 1}"/>
            </c:if>
        </c:forEach>
        <div class="stat-card">
            <div class="number">${acceptedCount}</div>
            <div class="label">Accepted</div>
        </div>

        <c:set var="rejectedCount" value="0"/>
        <c:forEach var="app" items="${applications}">
            <c:if test="${app.status == 'rejected'}">
                <c:set var="rejectedCount" value="${rejectedCount + 1}"/>
            </c:if>
        </c:forEach>
        <div class="stat-card">
            <div class="number">${rejectedCount}</div>
            <div class="label">Rejected</div>
        </div>

    </div>

    <!-- ─── QUICK ACTIONS ─────────────────────────────────── -->
<div style="margin-bottom:1.5rem; display:flex; gap:1rem;">
    <a href="${pageContext.request.contextPath}/jobs"
       class="btn btn-primary">Browse More Jobs</a>
    <a href="${pageContext.request.contextPath}/seeker/profile"
       class="btn btn-secondary">Edit My Profile</a>
</div>

    <!-- ─── APPLICATIONS TABLE ────────────────────────────── -->
    <div class="table-container">
        <h2>My Applications</h2>

        <c:choose>
            <c:when test="${empty applications}">
                <div class="empty-state">
                    <h3>No applications yet</h3>
                    <p>Start applying to jobs to track them here.</p>
                    <a href="${pageContext.request.contextPath}/jobs"
                       class="btn btn-primary" style="margin-top:1rem;">
                        Browse Jobs
                    </a>
                </div>
            </c:when>

            <c:otherwise>
                <table>
                    <thead>
                        <tr>
                            <th>Job Title</th>
                            <th>Company</th>
                            <th>Applied On</th>
                            <th>Status</th>
                            <th>Action</th>
                        </tr>
                    </thead>
                    <tbody>
                        <%-- Loop through every application and show a row --%>
                        <c:forEach var="app" items="${applications}">
                            <tr>
                                <td style="font-weight:600; color:#1a1a2e;">
                                    Job #${app.jobId}
                                </td>
                                <td>—</td>
                                <td style="color:#888; font-size:0.85rem;">
                                    ${app.appliedAt}
                                </td>
                                <%-- Status badge — color changes based on status --%>
                                <td>
                                    <span class="badge badge-${app.status}">
                                        ${app.status}
                                    </span>
                                </td>
                                <td>
                                    <a href="${pageContext.request.contextPath}/job/view?id=${app.jobId}"
                                       class="btn btn-secondary btn-sm">
                                        View Job
                                    </a>
                                </td>
                            </tr>
                        </c:forEach>
                    </tbody>
                </table>
            </c:otherwise>
        </c:choose>
    </div>

</div>

<!-- ─── FOOTER ─────────────────────────────────────────────── -->
<footer>
    <p>&copy; 2024 JobPortal. Built with Java Servlets + JSP + MySQL.</p>
</footer>

</body>
</html>