<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Recruiter Dashboard — JobPortal</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>

<!-- ─── NAVBAR ─────────────────────────────────────────────── -->
<nav class="navbar">
    <a href="${pageContext.request.contextPath}/" class="logo">Job<span>Portal</span></a>
    <ul class="nav-links">
        <li><a href="${pageContext.request.contextPath}/jobs">Browse Jobs</a></li>
        <li><a href="${pageContext.request.contextPath}/job/post">Post a Job</a></li>
        <li><a href="${pageContext.request.contextPath}/recruiter/dashboard">Dashboard</a></li>
        <li><a href="${pageContext.request.contextPath}/logout" class="btn-nav">Logout</a></li>
    </ul>
</nav>

<div class="container">

    <!-- ─── DASHBOARD HEADER ──────────────────────────────── -->
    <div class="dashboard-header">
        <h1>Welcome, ${sessionScope.username}! 🏢</h1>
        <p>Manage your job postings and review applicants</p>
    </div>

    <!-- ─── STATS CARDS ───────────────────────────────────── -->
    <div class="stats-grid">

        <div class="stat-card">
            <div class="number">${jobs.size()}</div>
            <div class="label">Jobs Posted</div>
        </div>

        <%-- Count total applications across all jobs --%>
        <c:set var="totalApps" value="0"/>
        <c:forEach var="job" items="${jobs}">
            <c:set var="totalApps" value="${totalApps + job.applications.size()}"/>
        </c:forEach>
        <div class="stat-card">
            <div class="number">${totalApps}</div>
            <div class="label">Total Applications</div>
        </div>

        <%-- Count open jobs --%>
        <c:set var="openJobs" value="0"/>
        <c:forEach var="job" items="${jobs}">
            <c:if test="${job.status == 'open'}">
                <c:set var="openJobs" value="${openJobs + 1}"/>
            </c:if>
        </c:forEach>
        <div class="stat-card">
            <div class="number">${openJobs}</div>
            <div class="label">Open Positions</div>
        </div>

    </div>

    <!-- ─── POST JOB BUTTON ───────────────────────────────── -->
    <div style="margin-bottom:1.5rem;">
        <a href="${pageContext.request.contextPath}/job/post"
           class="btn btn-primary">+ Post a New Job</a>
    </div>

    <!-- ─── JOBS + APPLICATIONS ───────────────────────────── -->
    <c:choose>
        <c:when test="${empty jobs}">
            <div class="empty-state">
                <h3>No jobs posted yet</h3>
                <p>Post your first job to start receiving applications.</p>
                <a href="${pageContext.request.contextPath}/job/post"
                   class="btn btn-primary" style="margin-top:1rem;">
                    Post a Job
                </a>
            </div>
        </c:when>

        <c:otherwise>
            <%-- Loop through each job the recruiter posted --%>
            <c:forEach var="job" items="${jobs}">

                <div class="table-container" style="margin-bottom:2rem;">

                    <!-- ─── JOB HEADER ─────────────────── -->
                    <div style="padding:1.2rem 1.5rem; border-bottom:1px solid #eee;
                                display:flex; justify-content:space-between;
                                align-items:center; flex-wrap:wrap; gap:0.5rem;">

                        <div>
                            <h2 style="font-size:1.1rem; color:#1a1a2e;">
                                ${job.title}
                            </h2>
                            <span style="color:#666; font-size:0.85rem;">
                                ${job.company} • ${job.location} • ${job.salaryRange}
                            </span>
                        </div>

                        <div style="display:flex; gap:0.8rem; align-items:center;">
                            <span class="badge badge-${job.status}">${job.status}</span>

                            <%-- View job button --%>
                            <a href="${pageContext.request.contextPath}/job/view?id=${job.jobId}"
                               class="btn btn-secondary btn-sm">View</a>

                            <%-- Close job button — only if open --%>
                            <c:if test="${job.status == 'open'}">
                                <form action="${pageContext.request.contextPath}/job/close"
                                      method="post" style="display:inline;">
                                    <input type="hidden" name="jobId" value="${job.jobId}"/>
                                    <button type="submit" class="btn btn-danger btn-sm"
                                            onclick="return confirm('Close this job posting?')">
                                        Close Job
                                    </button>
                                </form>
                            </c:if>
                        </div>
                    </div>

                    <!-- ─── APPLICATIONS FOR THIS JOB ─── -->
                    <c:choose>
                        <c:when test="${empty job.applications}">
                            <div style="padding:2rem; text-align:center; color:#888;">
                                No applications yet for this position.
                            </div>
                        </c:when>

                        <c:otherwise>
                            <table>
                                <thead>
                                    <tr>
                                        <th>Applicant ID</th>
                                        <th>Applied On</th>
                                        <th>Cover Letter</th>
                                        <th>Status</th>
                                        <th>Actions</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    <%-- Loop through applications for this job --%>
                                    <c:forEach var="app" items="${job.applications}">
                                        <tr>
                                            <td style="font-weight:600;">
    <a href="${pageContext.request.contextPath}/recruiter/applicant?seekerId=${app.seekerId}"
       style="color:#e94560;">
        View Applicant #${app.seekerId}
    </a>
</td>
                                            <td style="color:#888; font-size:0.85rem;">
                                                ${app.appliedAt}
                                            </td>
                                            <%-- Truncate cover letter --%>
                                            <td style="max-width:250px; overflow:hidden;
                                                       text-overflow:ellipsis; white-space:nowrap;
                                                       font-size:0.85rem; color:#555;"
                                                title="${app.coverLetter}">
                                                ${app.coverLetter}
                                            </td>
                                            <td>
                                                <span class="badge badge-${app.status}">
                                                    ${app.status}
                                                </span>
                                            </td>
                                            <%-- Status update buttons --%>
                                            <%-- Why three separate forms? Each button
                                                 submits a different status value --%>
                                            <td>
                                                <div style="display:flex; gap:0.4rem;">

                                                    <c:if test="${app.status != 'accepted'}">
                                                        <form action="${pageContext.request.contextPath}/application/update"
                                                              method="post">
                                                            <input type="hidden" name="appId" value="${app.appId}"/>
                                                            <input type="hidden" name="status" value="accepted"/>
                                                            <button type="submit"
                                                                    class="btn btn-success btn-sm">
                                                                Accept
                                                            </button>
                                                        </form>
                                                    </c:if>

                                                    <c:if test="${app.status != 'rejected'}">
                                                        <form action="${pageContext.request.contextPath}/application/update"
                                                              method="post">
                                                            <input type="hidden" name="appId" value="${app.appId}"/>
                                                            <input type="hidden" name="status" value="rejected"/>
                                                            <button type="submit"
                                                                    class="btn btn-danger btn-sm">
                                                                Reject
                                                            </button>
                                                        </form>
                                                    </c:if>

                                                    <c:if test="${app.status == 'pending'}">
                                                        <form action="${pageContext.request.contextPath}/application/update"
                                                              method="post">
                                                            <input type="hidden" name="appId" value="${app.appId}"/>
                                                            <input type="hidden" name="status" value="reviewed"/>
                                                            <button type="submit"
                                                                    class="btn btn-warning btn-sm">
                                                                Mark Reviewed
                                                            </button>
                                                        </form>
                                                    </c:if>

                                                </div>
                                            </td>
                                        </tr>
                                    </c:forEach>
                                </tbody>
                            </table>
                        </c:otherwise>
                    </c:choose>

                </div>

            </c:forEach>
        </c:otherwise>
    </c:choose>

</div>

<!-- ─── FOOTER ─────────────────────────────────────────────── -->
<footer>
    <p>&copy; 2024 JobPortal. Built with Java Servlets + JSP + MySQL.</p>
</footer>

</body>
</html>