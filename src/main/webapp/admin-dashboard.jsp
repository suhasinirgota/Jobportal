<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Admin Dashboard — JobPortal</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>

<!-- ─── NAVBAR ─────────────────────────────────────────────── -->
<nav class="navbar">
    <a href="${pageContext.request.contextPath}/" class="logo">
        Job<span>Portal</span>
        <span style="background:#e94560; color:white; font-size:0.6rem;
                     padding:0.2rem 0.5rem; border-radius:4px;
                     margin-left:0.5rem; vertical-align:middle;">ADMIN</span>
    </a>
    <ul class="nav-links">
        <li>
            <a href="${pageContext.request.contextPath}/admin/dashboard"
               style="${activeTab == 'overview' ? 'color:#e94560;' : ''}">
               Overview
            </a>
        </li>
        <li>
            <a href="${pageContext.request.contextPath}/admin/dashboard?action=users"
               style="${activeTab == 'users' ? 'color:#e94560;' : ''}">
               Users
            </a>
        </li>
        <li>
            <a href="${pageContext.request.contextPath}/admin/dashboard?action=jobs"
               style="${activeTab == 'jobs' ? 'color:#e94560;' : ''}">
               Jobs
            </a>
        </li>
        <li>
            <a href="${pageContext.request.contextPath}/logout"
               class="btn-nav">Logout</a>
        </li>
    </ul>
</nav>

<div class="container">

    <!-- ─── HEADER ────────────────────────────────────────── -->
    <div class="dashboard-header">
        <h1>Admin Control Panel 🛡️</h1>
        <p>Manage all users, jobs and applications</p>
    </div>

    <!-- ─── SUCCESS MESSAGE ───────────────────────────────── -->
    <c:if test="${not empty param.success}">
        <div class="alert alert-success">${param.success}</div>
    </c:if>

    <!-- ─── STATS GRID ────────────────────────────────────── -->
    <div class="stats-grid">
        <div class="stat-card">
            <div class="number">${totalUsers}</div>
            <div class="label">Total Users</div>
        </div>
        <div class="stat-card">
            <div class="number">${totalSeekers}</div>
            <div class="label">Job Seekers</div>
        </div>
        <div class="stat-card">
            <div class="number">${totalRecruiters}</div>
            <div class="label">Recruiters</div>
        </div>
        <div class="stat-card">
            <div class="number">${openJobs}</div>
            <div class="label">Open Jobs</div>
        </div>
        <div class="stat-card">
            <div class="number">${totalJobs}</div>
            <div class="label">Total Jobs</div>
        </div>
        <div class="stat-card">
            <div class="number">${totalApps}</div>
            <div class="label">Applications</div>
        </div>
    </div>

    <!-- ─── OVERVIEW TAB ──────────────────────────────────── -->
    <c:if test="${activeTab == 'overview'}">
        <div style="display:flex; gap:1rem; flex-wrap:wrap; margin-top:1rem;">
            <a href="${pageContext.request.contextPath}/admin/dashboard?action=users"
               class="btn btn-primary">Manage Users</a>
            <a href="${pageContext.request.contextPath}/admin/dashboard?action=jobs"
               class="btn btn-secondary">Manage Jobs</a>
        </div>
    </c:if>

    <!-- ─── USERS TAB ─────────────────────────────────────── -->
    <c:if test="${activeTab == 'users'}">
        <div class="table-container" style="margin-top:1.5rem;">
            <h2>All Users (${totalUsers})</h2>
            <c:choose>
                <c:when test="${empty users}">
                    <div class="empty-state">
                        <h3>No users found</h3>
                    </div>
                </c:when>
                <c:otherwise>
                    <table>
                        <thead>
                            <tr>
                                <th>ID</th>
                                <th>Username</th>
                                <th>Email</th>
                                <th>Role</th>
                                <th>Action</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:forEach var="user" items="${users}">
                                <tr>
                                    <td style="color:#888;">#${user.userId}</td>
                                    <td style="font-weight:600;">
                                        ${user.username}
                                    </td>
                                    <td style="color:#555;">${user.email}</td>
                                    <td>
                                        <span class="badge
                                            ${user.role == 'admin' ? 'badge-accepted' :
                                              user.role == 'recruiter' ? 'badge-reviewed' :
                                              'badge-pending'}">
                                            ${user.role}
                                        </span>
                                    </td>
                                    <td>
                                        <%-- Can't delete admin accounts --%>
                                        <c:if test="${user.role != 'admin'}">
                                            <form action="${pageContext.request.contextPath}/admin/dashboard"
                                                  method="post" style="display:inline;">
                                                <input type="hidden" name="action" value="deleteUser"/>
                                                <input type="hidden" name="userId" value="${user.userId}"/>
                                                <button type="submit"
                                                        class="btn btn-danger btn-sm"
                                                        onclick="return confirm('Delete user ${user.username}? This cannot be undone.')">
                                                    Delete
                                                </button>
                                            </form>
                                        </c:if>
                                        <c:if test="${user.role == 'admin'}">
                                            <span style="color:#888; font-size:0.8rem;">
                                                Protected
                                            </span>
                                        </c:if>
                                    </td>
                                </tr>
                            </c:forEach>
                        </tbody>
                    </table>
                </c:otherwise>
            </c:choose>
        </div>
    </c:if>

    <!-- ─── JOBS TAB ──────────────────────────────────────── -->
    <c:if test="${activeTab == 'jobs'}">
        <div class="table-container" style="margin-top:1.5rem;">
            <h2>All Jobs (${totalJobs})</h2>
            <c:choose>
                <c:when test="${empty jobs}">
                    <div class="empty-state">
                        <h3>No jobs found</h3>
                    </div>
                </c:when>
                <c:otherwise>
                    <table>
                        <thead>
                            <tr>
                                <th>ID</th>
                                <th>Title</th>
                                <th>Company</th>
                                <th>Location</th>
                                <th>Type</th>
                                <th>Status</th>
                                <th>Action</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:forEach var="job" items="${jobs}">
                                <tr>
                                    <td style="color:#888;">#${job.jobId}</td>
                                    <td style="font-weight:600;">${job.title}</td>
                                    <td>${job.company}</td>
                                    <td style="color:#555;">${job.location}</td>
                                    <td>
                                        <span class="badge badge-reviewed">
                                            ${job.jobType}
                                        </span>
                                    </td>
                                    <td>
                                        <span class="badge badge-${job.status}">
                                            ${job.status}
                                        </span>
                                    </td>
                                    <td>
                                        <form action="${pageContext.request.contextPath}/admin/dashboard"
                                              method="post" style="display:inline;">
                                            <input type="hidden" name="action" value="deleteJob"/>
                                            <input type="hidden" name="jobId" value="${job.jobId}"/>
                                            <button type="submit"
                                                    class="btn btn-danger btn-sm"
                                                    onclick="return confirm('Delete this job? All applications will be lost.')">
                                                Delete
                                            </button>
                                        </form>
                                    </td>
                                </tr>
                            </c:forEach>
                        </tbody>
                    </table>
                </c:otherwise>
            </c:choose>
        </div>
    </c:if>

</div>

<footer>
    <p>&copy; 2024 JobPortal. Built with Java Servlets + JSP + MySQL.</p>
</footer>

</body>
</html>