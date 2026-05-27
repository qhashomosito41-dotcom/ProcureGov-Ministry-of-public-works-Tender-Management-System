<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Login — ProcureGov</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<div class="auth-page">
    <div class="auth-card">
        <div class="auth-logo">
            <img src="${pageContext.request.contextPath}/images/logo.jpg" alt="ProcureGov Logo" class="auth-logo-img">
            <h1>Procure<span>Gov</span></h1>
            <p>Ministry of Public Works &mdash; Kingdom of Lesotho</p>
            <p>Tender Management System</p>
        </div>

        <c:if test="${not empty param.message}">
            <div class="alert alert-success">${param.message}</div>
        </c:if>
        <c:if test="${not empty param.error}">
            <div class="alert alert-error">${param.error}</div>
        </c:if>
        <c:if test="${not empty error}">
            <div class="alert alert-error">${error}</div>
        </c:if>

        <h2 class="auth-title">Sign In</h2>

        <form method="post" action="${pageContext.request.contextPath}/login">
            <div class="form-group">
                <label class="form-label" for="email">Email Address <span class="required">*</span></label>
                <input type="email" id="email" name="email" class="form-control"
                       placeholder="Enter your email" required autofocus>
            </div>
            <div class="form-group">
                <label class="form-label" for="password">Password <span class="required">*</span></label>
                <input type="password" id="password" name="password" class="form-control"
                       placeholder="Enter your password" required>
            </div>
            <button type="submit" class="btn btn-primary" style="width:100%;padding:10px;">Sign In</button>
        </form>

        <p style="margin-top:20px;text-align:center;font-size:13px;color:#6c757d;">
            New supplier? <a href="${pageContext.request.contextPath}/register">Register here</a>
        </p>

        <div style="margin-top:24px;padding-top:16px;border-top:1px solid #dee2e6;font-size:11px;color:#6c757d;text-align:center;">
            Ministry staff accounts are managed by the ICT Directorate.<br>
            Contact your administrator if you cannot log in.
        </div>
    </div>
</div>
</body>
</html>