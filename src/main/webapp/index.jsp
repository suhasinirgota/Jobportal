<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>JobPortal — Find Your Dream Job</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>

<!-- ─── NAVBAR ─────────────────────────────────────────────── -->
<nav class="navbar">
    <div class="logo">Job<span>Portal</span></div>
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

<!-- ─── HERO SECTION ───────────────────────────────────────── -->
<section class="hero">
    <h1>Find Your Dream Job Today</h1>
    <p>Thousands of jobs from top companies — all in one place</p>
    <form class="hero-search" action="${pageContext.request.contextPath}/job/search" method="get">
        <input type="text" name="q" placeholder="Search jobs, companies, locations..." />
        <button type="submit" class="btn btn-primary">Search</button>
    </form>
</section>

<!-- ─── STATS SECTION ──────────────────────────────────────── -->
<div class="container">
    <div class="stats-grid" style="margin-top: 2rem;">
        <div class="stat-card">
            <div class="number">500+</div>
            <div class="label">Jobs Posted</div>
        </div>
        <div class="stat-card">
            <div class="number">200+</div>
            <div class="label">Companies</div>
        </div>
        <div class="stat-card">
            <div class="number">1000+</div>
            <div class="label">Job Seekers</div>
        </div>
        <div class="stat-card">
            <div class="number">300+</div>
            <div class="label">Placements</div>
        </div>
    </div>

    <!-- ─── CALL TO ACTION ─────────────────────────────────── -->
    <c:if test="${empty sessionScope.user}">
        <div style="display:flex; gap:1.5rem; margin-top:3rem; flex-wrap:wrap;">

            <!-- Seeker CTA card -->
            <div style="flex:1; min-width:280px; background:white; padding:2rem;
                        border-radius:16px; box-shadow:0 2px 8px rgba(0,0,0,0.08);
                        text-align:center;">
                <h2 style="color:#1a1a2e; margin-bottom:0.8rem;">Looking for a Job?</h2>
                <p style="color:#666; margin-bottom:1.5rem;">
                    Browse thousands of openings and apply with one click.
                </p>
                <a href="${pageContext.request.contextPath}/register"
                   class="btn btn-primary">Join as Job Seeker</a>
            </div>

            <!-- Recruiter CTA card -->
            <div style="flex:1; min-width:280px; background:white; padding:2rem;
                        border-radius:16px; box-shadow:0 2px 8px rgba(0,0,0,0.08);
                        text-align:center;">
                <h2 style="color:#1a1a2e; margin-bottom:0.8rem;">Hiring Talent?</h2>
                <p style="color:#666; margin-bottom:1.5rem;">
                    Post jobs and find the best candidates fast.
                </p>
                <a href="${pageContext.request.contextPath}/register"
                   class="btn btn-secondary">Join as Recruiter</a>
            </div>

        </div>
    </c:if>

    <!-- ─── LATEST JOBS PREVIEW ────────────────────────────── -->
    <div style="margin-top:3rem;">
        <div style="display:flex; justify-content:space-between; align-items:center;">
            <h2 style="color:#1a1a2e; font-size:1.5rem;">Latest Job Openings</h2>
            <a href="${pageContext.request.contextPath}/jobs"
               class="btn btn-secondary btn-sm">View All Jobs</a>
        </div>
        <p style="color:#888; margin-top:1rem;">
            Browse all available positions and find the perfect match for your skills.
        </p>
        <div style="margin-top:1rem;">
            <a href="${pageContext.request.contextPath}/jobs"
               class="btn btn-primary">Browse All Jobs</a>
        </div>
    </div>

</div>

<!-- ─── FOOTER ─────────────────────────────────────────────── -->
<footer>
    <p>&copy; 2024 JobPortal. Built with Java Servlets + JSP + MySQL.</p>
</footer>

</body>
</html>