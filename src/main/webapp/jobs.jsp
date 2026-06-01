<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Browse Jobs — JobPortal</title>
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

<!-- ─── PAGE HEADER + FILTERS ───────────────────────────────── -->
<div style="background:linear-gradient(135deg,#1a1a2e,#16213e);
            padding:2.5rem 2rem; color:white;">

    <h1 style="font-size:1.8rem; margin-bottom:0.5rem; text-align:center;">
        <c:choose>
            <c:when test="${not empty keyword}">
                Results for: "<span style="color:#e94560;">${keyword}</span>"
            </c:when>
            <c:otherwise>All Open Jobs</c:otherwise>
        </c:choose>
    </h1>
    <p style="opacity:0.8; text-align:center; margin-bottom:1.5rem;">
        ${totalJobs} job(s) found
    </p>

    <form action="${pageContext.request.contextPath}/jobs" method="get"
          style="max-width:800px; margin:0 auto;">
        <div style="display:flex; gap:0.8rem; flex-wrap:wrap;">

            <input type="text" name="q" value="${keyword}"
                   placeholder="Job title or company..."
                   style="flex:2; min-width:200px; padding:0.8rem 1rem;
                          border:none; border-radius:8px; font-size:0.9rem;
                          outline:none;" />

            <input type="text" name="location" value="${filterLocation}"
                   placeholder="Location..."
                   style="flex:1; min-width:140px; padding:0.8rem 1rem;
                          border:none; border-radius:8px; font-size:0.9rem;
                          outline:none;" />

            <select name="jobType"
                    style="flex:1; min-width:140px; padding:0.8rem 1rem;
                           border:none; border-radius:8px; font-size:0.9rem;
                           outline:none; cursor:pointer;">
                <option value="">All Types</option>
                <option value="full-time"  ${filterJobType == 'full-time'  ? 'selected' : ''}>Full Time</option>
                <option value="part-time"  ${filterJobType == 'part-time'  ? 'selected' : ''}>Part Time</option>
                <option value="remote"     ${filterJobType == 'remote'     ? 'selected' : ''}>Remote</option>
                <option value="internship" ${filterJobType == 'internship' ? 'selected' : ''}>Internship</option>
                <option value="contract"   ${filterJobType == 'contract'   ? 'selected' : ''}>Contract</option>
            </select>

            <button type="submit" class="btn btn-primary"
                    style="padding:0.8rem 1.5rem;">Filter</button>

            <c:if test="${not empty keyword or not empty filterLocation
                          or not empty filterJobType}">
                <a href="${pageContext.request.contextPath}/jobs"
                   class="btn btn-secondary" style="padding:0.8rem 1rem;">
                   Clear
                </a>
            </c:if>

        </div>
    </form>
</div>

<!-- ─── JOB LISTINGS ────────────────────────────────────────── -->
<div class="container">

    <c:if test="${sessionScope.role == 'recruiter'}">
        <div style="text-align:right; margin-bottom:1rem;">
            <a href="${pageContext.request.contextPath}/job/post"
               class="btn btn-primary">+ Post a New Job</a>
        </div>
    </c:if>

    <c:choose>
        <c:when test="${empty jobs}">
            <div class="empty-state">
                <h3>No jobs found</h3>
                <p>Try different filters or search keywords.</p>
                <a href="${pageContext.request.contextPath}/jobs"
                   class="btn btn-secondary" style="margin-top:1rem;">
                   View All Jobs
                </a>
            </div>
        </c:when>

        <c:otherwise>
            <div class="jobs-grid">
                <c:forEach var="job" items="${jobs}">
                    <div class="job-card">
                        <h3>${job.title}</h3>
                        <div class="company">${job.company}</div>
                        <div class="meta">
                            <span>📍 ${job.location}</span>
                            <span>💰 ${job.salaryRange}</span>
                            <span class="badge badge-open">${job.jobType}</span>
                        </div>
                        <p class="description">${job.description}</p>
                        <div style="display:flex; justify-content:space-between;
                                    align-items:center; margin-top:0.5rem;">
                            <small style="color:#888;">${job.postedAt}</small>
                            <a href="${pageContext.request.contextPath}/job/view?id=${job.jobId}"
                               class="btn btn-primary btn-sm">View Job</a>
                        </div>
                    </div>
                </c:forEach>
            </div>

            <!-- ─── PAGINATION ───────────────────────────────── -->
            <%-- Why show pagination only when more than 1 page? --%>
            <%-- No point showing page buttons if everything fits on one page --%>
            <c:if test="${totalPages > 1}">
                <div style="display:flex; justify-content:center; align-items:center;
                            gap:0.5rem; margin-top:2.5rem; flex-wrap:wrap;">

                    <%-- Previous button --%>
                    <c:choose>
                        <c:when test="${currentPage > 1}">
                            <a href="${pageContext.request.contextPath}/jobs?page=${currentPage - 1}&q=${keyword}&location=${filterLocation}&jobType=${filterJobType}"
                               class="btn btn-secondary btn-sm">← Prev</a>
                        </c:when>
                        <c:otherwise>
                            <button class="btn btn-secondary btn-sm"
                                    disabled style="opacity:0.4;">← Prev</button>
                        </c:otherwise>
                    </c:choose>

                    <%-- Page number buttons --%>
                    <%-- Why c:forEach with varStatus? Lets us loop from 1 to totalPages --%>
                    <c:forEach begin="1" end="${totalPages}" var="i">
                        <c:choose>
                            <c:when test="${i == currentPage}">
                                <%-- Current page — highlighted --%>
                                <span style="background:#e94560; color:white;
                                             padding:0.4rem 0.9rem; border-radius:25px;
                                             font-weight:600; font-size:0.85rem;">
                                    ${i}
                                </span>
                            </c:when>
                            <c:otherwise>
                                <a href="${pageContext.request.contextPath}/jobs?page=${i}&q=${keyword}&location=${filterLocation}&jobType=${filterJobType}"
                                   style="background:white; color:#333; padding:0.4rem 0.9rem;
                                          border-radius:25px; font-size:0.85rem;
                                          box-shadow:0 1px 4px rgba(0,0,0,0.1);">
                                    ${i}
                                </a>
                            </c:otherwise>
                        </c:choose>
                    </c:forEach>

                    <%-- Next button --%>
                    <c:choose>
                        <c:when test="${currentPage < totalPages}">
                            <a href="${pageContext.request.contextPath}/jobs?page=${currentPage + 1}&q=${keyword}&location=${filterLocation}&jobType=${filterJobType}"
                               class="btn btn-secondary btn-sm">Next →</a>
                        </c:when>
                        <c:otherwise>
                            <button class="btn btn-secondary btn-sm"
                                    disabled style="opacity:0.4;">Next →</button>
                        </c:otherwise>
                    </c:choose>

                </div>

                <%-- Page info text --%>
                <p style="text-align:center; color:#888; font-size:0.85rem;
                           margin-top:0.8rem;">
                    Page ${currentPage} of ${totalPages} — ${totalJobs} total jobs
                </p>
            </c:if>

        </c:otherwise>
    </c:choose>

</div>

<!-- ─── FOOTER ─────────────────────────────────────────────── -->
<footer>
    <p>&copy; 2024 JobPortal. Built with Java Servlets + JSP + MySQL.</p>
</footer>

</body>
</html>