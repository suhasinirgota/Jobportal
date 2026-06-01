<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Login — JobPortal</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>

<!-- ─── NAVBAR ─────────────────────────────────────────────── -->
<nav class="navbar">
    <a href="${pageContext.request.contextPath}/" class="logo">Job<span>Portal</span></a>
    <ul class="nav-links">
        <li><a href="${pageContext.request.contextPath}/jobs">Browse Jobs</a></li>
        <li><a href="${pageContext.request.contextPath}/register" class="btn-nav">Register</a></li>
    </ul>
</nav>

<!-- ─── LOGIN FORM ──────────────────────────────────────────── -->
<div class="container">
    <div class="form-container">
        <h2>Welcome Back</h2>

        <%-- Show error message if login failed --%>
        <%-- Why requestScope? The Servlet sets this attribute
             before forwarding to this page --%>
        <c:if test="${not empty requestScope.error}">
            <div class="alert alert-error">${requestScope.error}</div>
        </c:if>

        <%-- Show success message after registration --%>
        <c:if test="${not empty requestScope.success}">
            <div class="alert alert-success">${requestScope.success}</div>
        </c:if>

        <%-- action="/login" sends form data to AuthServlet --%>
        <%-- method="post" so password is not visible in URL --%>
        <form action="${pageContext.request.contextPath}/login" method="post">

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
                       placeholder="Enter your password"
                       required />
            </div>

            <button type="submit" class="btn btn-primary">Login</button>

        </form>

        <%-- Link to register if they don't have an account --%>
        <p style="text-align:center; margin-top:1.2rem; color:#666; font-size:0.9rem;">
            Don't have an account?
            <a href="${pageContext.request.contextPath}/register"
               style="color:#e94560; font-weight:600;">Register here</a>
        </p>

    </div>
</div>

<!-- ─── FOOTER ─────────────────────────────────────────────── -->
<footer>
    <p>&copy; 2024 JobPortal. Built with Java Servlets + JSP + MySQL.</p>
</footer>

</body>
</html>