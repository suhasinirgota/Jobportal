<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Server Error — JobPortal</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<nav class="navbar">
    <a href="${pageContext.request.contextPath}/" class="logo">Job<span>Portal</span></a>
</nav>
<div class="container">
    <div class="empty-state" style="margin-top:4rem;">
        <h1 style="font-size:5rem; color:#e94560;">500</h1>
        <h3>Something Went Wrong</h3>
        <p>An internal server error occurred. Please try again later.</p>
        <a href="${pageContext.request.contextPath}/"
           class="btn btn-primary" style="margin-top:1.5rem;">
            Go Home
        </a>
    </div>
</div>
</body>
</html>