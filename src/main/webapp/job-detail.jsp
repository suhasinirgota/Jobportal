<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>${job.title} — JobPortal</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>

<!-- ─── NAVBAR ─────────────────────────────────────────────── -->
<nav class="navbar">
    <a href="${pageContext.request.contextPath}/" class="logo">Job<span>Portal</span></a>
    <ul class="nav-links">
        <li><a href="${pageContext.request.contextPath}/jobs">Browse Jobs</a></li>
        <c:choose>
            <c:when test="${not empty sessionScope.user}">
                <li><a href="${pageContext.request.contextPath}/${sessionScope.role}/dashboard">Dashboard</a></li>
                <li><a href="${pageContext.request.contextPath}/logout" class="btn-nav">Logout</a></li>
            </c:when>
            <c:otherwise>
                <li><a href="${pageContext.request.contextPath}/login">Login</a></li>
                <li><a href="${pageContext.request.contextPath}/register" class="btn-nav">Register</a></li>
            </c:otherwise>
        </c:choose>
    </ul>
</nav>

<div class="container">

    <%-- Back button --%>
    <a href="${pageContext.request.contextPath}/jobs"
       style="display:inline-block; margin-bottom:1rem;
              color:#e94560; font-weight:600;">
        ← Back to Jobs
    </a>

    <div class="job-detail">

        <%-- Job header --%>
        <h1>${job.title}</h1>
        <div class="company-name">${job.company}</div>

        <%-- Job meta info --%>
        <div class="job-meta">
            <span>📍 ${job.location}</span>
            <span>💰 ${job.salaryRange}</span>
            <span>📅 Posted: ${job.postedAt}</span>
            <%-- Status badge --%>
            <span class="badge badge-${job.status}">${job.status}</span>
        </div>

        <%-- Full job description --%>
        <div class="description-section">
            <h3>Job Description</h3>
            <%-- Why pre-wrap? Preserves line breaks from the textarea --%>
            <p style="white-space: pre-wrap; color:#555; line-height:1.8;">
                ${job.description}
            </p>
        </div>

        <%-- Action buttons — different for each role --%>
        <%-- This is role-based UI — same page, different actions --%>
        <div style="margin-top:2rem; padding-top:1.5rem; border-top:1px solid #eee;">

            <c:choose>

                <%-- GUEST — not logged in --%>
                <c:when test="${empty sessionScope.user}">
                    <p style="color:#666; margin-bottom:1rem;">
                        Please login to apply for this job.
                    </p>
                    <a href="${pageContext.request.contextPath}/login"
                       class="btn btn-primary">Login to Apply</a>
                </c:when>

                <%-- SEEKER — can apply --%>
                <c:when test="${sessionScope.role == 'seeker'}">
                    <c:choose>
                        <%-- Already applied — show disabled button --%>
                        <c:when test="${alreadyApplied}">
                            <button class="btn btn-secondary" disabled
                                    style="cursor:not-allowed; opacity:0.6;">
                                ✓ Already Applied
                            </button>
                        </c:when>
                        <%-- Job is closed --%>
                        <c:when test="${job.status == 'closed'}">
                            <button class="btn btn-secondary" disabled
                                    style="cursor:not-allowed; opacity:0.6;">
                                This job is closed
                            </button>
                        </c:when>
                        <%-- Can apply --%>
                        <c:otherwise>
                            <a href="${pageContext.request.contextPath}/job/apply?jobId=${job.jobId}"
                               class="btn btn-primary">Apply Now</a>
                        </c:otherwise>
                    </c:choose>
                </c:when>

                <%-- RECRUITER — can close their own job --%>
                <c:when test="${sessionScope.role == 'recruiter' &&
                                sessionScope.userId == job.recruiterId}">
                    <c:if test="${job.status == 'open'}">
                        <form action="${pageContext.request.contextPath}/job/close"
                              method="post"
                              style="display:inline;">
                            <input type="hidden" name="jobId" value="${job.jobId}" />
                            <button type="submit" class="btn btn-danger"
                                    onclick="return confirm('Close this job posting?')">
                                Close Job
                            </button>
                        </form>
                    </c:if>
                    <a href="${pageContext.request.contextPath}/recruiter/dashboard"
                       class="btn btn-secondary" style="margin-left:1rem;">
                        View Applications
                    </a>
                </c:when>

            </c:choose>
        </div>

    </div>
</div>

<!-- ─── FOOTER ─────────────────────────────────────────────── -->
<footer>
    <p>&copy; 2024 JobPortal. Built with Java Servlets + JSP + MySQL.</p>
</footer>

</body>
</html>