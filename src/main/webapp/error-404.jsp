<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Page Not Found — JobPortal</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<nav class="navbar">
    <a href="${pageContext.request.contextPath}/" class="logo">Job<span>Portal</span></a>
</nav>
<div class="container">
    <div class="empty-state" style="margin-top:4rem;">
        <h1 style="font-size:5rem; color:#e94560;">404</h1>
        <h3>Page Not Found</h3>
        <p>The page you're looking for doesn't exist.</p>
        <a href="${pageContext.request.contextPath}/"
           class="btn btn-primary" style="margin-top:1.5rem;">
            Go Home
        </a>
    </div>
</div>
</body>
</html>