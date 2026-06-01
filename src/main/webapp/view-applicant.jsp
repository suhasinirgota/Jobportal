<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Applicant Profile — JobPortal</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>

<nav class="navbar">
    <a href="${pageContext.request.contextPath}/" class="logo">Job<span>Portal</span></a>
    <ul class="nav-links">
        <li><a href="${pageContext.request.contextPath}/recruiter/dashboard">Dashboard</a></li>
        <li><a href="${pageContext.request.contextPath}/logout" class="btn-nav">Logout</a></li>
    </ul>
</nav>

<div class="container">

    <a href="${pageContext.request.contextPath}/recruiter/dashboard"
       style="display:inline-block; margin-bottom:1rem;
              color:#e94560; font-weight:600;">
        ← Back to Dashboard
    </a>

    <div class="job-detail">

        <%-- Header --%>
        <div style="display:flex; align-items:center; gap:1.5rem; margin-bottom:1.5rem;">
            <%-- Avatar circle with initials --%>
            <div style="width:70px; height:70px; border-radius:50%;
                        background:linear-gradient(135deg,#e94560,#1a1a2e);
                        display:flex; align-items:center; justify-content:center;
                        color:white; font-size:1.8rem; font-weight:700;
                        flex-shrink:0;">
                <c:choose>
                    <c:when test="${not empty profile && not empty profile.fullName}">
                        ${profile.fullName.substring(0,1).toUpperCase()}
                    </c:when>
                    <c:otherwise>
                        ${applicant.username.substring(0,1).toUpperCase()}
                    </c:otherwise>
                </c:choose>
            </div>
            <div>
                <h1 style="font-size:1.8rem; color:#1a1a2e;">
                    <c:choose>
                        <c:when test="${not empty profile && not empty profile.fullName}">
                            ${profile.fullName}
                        </c:when>
                        <c:otherwise>
                            ${applicant.username}
                        </c:otherwise>
                    </c:choose>
                </h1>
                <p style="color:#666;">@${applicant.username} • ${applicant.email}</p>
            </div>
        </div>

        <%-- Skills --%>
        <c:if test="${not empty profile && not empty profile.skills}">
            <div style="margin-bottom:1.5rem;">
                <h3 style="color:#1a1a2e; margin-bottom:0.8rem;">Skills</h3>
                <div style="display:flex; flex-wrap:wrap; gap:0.5rem;">
                    <%-- Split skills by comma and show as chips --%>
                    <c:forTokens var="skill" items="${profile.skills}" delims=",">
                        <span style="background:#e94560; color:white;
                                     padding:0.3rem 0.8rem; border-radius:20px;
                                     font-size:0.85rem;">${skill.trim()}</span>
                    </c:forTokens>
                </div>
            </div>
        </c:if>

        <%-- Experience --%>
        <c:if test="${not empty profile && not empty profile.experience}">
            <div style="margin-bottom:1.5rem;">
                <h3 style="color:#1a1a2e; margin-bottom:0.8rem;">
                    Experience & Education
                </h3>
                <p style="white-space:pre-wrap; color:#555; line-height:1.8;">
                    ${profile.experience}
                </p>
            </div>
        </c:if>

        <%-- Resume download --%>
        <%-- Resume download --%>
<c:if test="${not empty profile && not empty profile.resumeFilename}">
    <div style="margin-bottom:1.5rem; padding:1.2rem;
                background:#f8f9fa; border-radius:8px;
                border-left:4px solid #e94560;">
        <h3 style="color:#1a1a2e; margin-bottom:0.8rem;">Resume</h3>
        <div style="display:flex; align-items:center;
                    justify-content:space-between; flex-wrap:wrap; gap:1rem;">
            <div>
                <p style="color:#555; font-size:0.9rem;">
                    📄 ${profile.resumeFilename}
                </p>
                <p style="color:#888; font-size:0.8rem; margin-top:0.2rem;">
                    Click to download the applicant's resume
                </p>
            </div>
            <%-- Download button — hits ResumeDownloadServlet --%>
            <a href="${pageContext.request.contextPath}/recruiter/download-resume?seekerId=${applicant.userId}"
               class="btn btn-primary">
                ⬇ Download Resume
            </a>
        </div>
    </div>
</c:if>

        <%-- No profile yet --%>
        <c:if test="${empty profile}">
            <div class="empty-state">
                <h3>No profile yet</h3>
                <p>This applicant hasn't filled in their profile details.</p>
            </div>
        </c:if>

        <a href="${pageContext.request.contextPath}/recruiter/dashboard"
           class="btn btn-primary">Back to Dashboard</a>

    </div>
</div>

<footer>
    <p>&copy; 2024 JobPortal. Built with Java Servlets + JSP + MySQL.</p>
</footer>

</body>
</html>