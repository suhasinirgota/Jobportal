<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Register — JobPortal</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>

<!-- ─── NAVBAR ─────────────────────────────────────────────── -->
<nav class="navbar">
    <a href="${pageContext.request.contextPath}/" class="logo">Job<span>Portal</span></a>
    <ul class="nav-links">
        <li><a href="${pageContext.request.contextPath}/jobs">Browse Jobs</a></li>
        <li><a href="${pageContext.request.contextPath}/login" class="btn-nav">Login</a></li>
    </ul>
</nav>

<!-- ─── REGISTER FORM ───────────────────────────────────────── -->
<div class="container">
    <div class="form-container">
        <h2>Create Account</h2>

        <%-- Show error if registration failed --%>
        <c:if test="${not empty requestScope.error}">
            <div class="alert alert-error">${requestScope.error}</div>
        </c:if>

        <form action="${pageContext.request.contextPath}/register" method="post">

            <div class="form-group">
                <label for="username">Username</label>
                <input type="text"
                       id="username"
                       name="username"
                       placeholder="Choose a username"
                       required
                       minlength="3"
                       maxlength="50" />
            </div>

            <div class="form-group">
                <label for="email">Email Address</label>
                <input type="email"
                       id="email"
                       name="email"
                       placeholder="Enter your email"
                       required />
            </div>

            <div class="form-group">
                <label for="password">Password</label>
                <input type="password"
                       id="password"
                       name="password"
                       placeholder="Minimum 6 characters"
                       required
                       minlength="6" />
            </div>

            <%-- Role selector — this is the key feature --%>
            <%-- Why a dropdown? Limits choices to valid roles only --%>
            <div class="form-group">
                <label for="role">I am a...</label>
                <select id="role" name="role" required>
                    <option value="" disabled selected>Select your role</option>
                    <option value="seeker">Job Seeker — looking for work</option>
                    <option value="recruiter">Recruiter — hiring talent</option>
                </select>
            </div>

            <button type="submit" class="btn btn-primary">Create Account</button>

        </form>

        <%-- Role explanation cards --%>
        <%-- Why? Helps users understand what each role means --%>
        <div style="display:flex; gap:1rem; margin-top:1.5rem;">
            <div style="flex:1; background:#f8f9fa; padding:1rem;
                        border-radius:8px; font-size:0.85rem; color:#555;">
                <strong style="color:#1a1a2e;">Job Seeker</strong><br/>
                Browse jobs, apply, track applications
            </div>
            <div style="flex:1; background:#f8f9fa; padding:1rem;
                        border-radius:8px; font-size:0.85rem; color:#555;">
                <strong style="color:#1a1a2e;">Recruiter</strong><br/>
                Post jobs, manage listings, review applicants
            </div>
        </div>

        <p style="text-align:center; margin-top:1.2rem; color:#666; font-size:0.9rem;">
            Already have an account?
            <a href="${pageContext.request.contextPath}/login"
               style="color:#e94560; font-weight:600;">Login here</a>
        </p>

    </div>
</div>

<!-- ─── FOOTER ─────────────────────────────────────────────── -->
<footer>
    <p>&copy; 2024 JobPortal. Built with Java Servlets + JSP + MySQL.</p>
</footer>

</body>
</html>