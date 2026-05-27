<%@ page contentType="text/html;charset=UTF-8" language="java" isErrorPage="true" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Page Not Found — ProcureGov</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body style="background:#F4F6F9;">
<div style="display:flex;align-items:center;justify-content:center;min-height:100vh;">
    <div style="text-align:center;max-width:500px;padding:40px;">
        <div style="font-size:80px;color:#DEE2E6;">404</div>
        <h2 style="font-size:22px;color:#003580;margin-bottom:12px;">Page Not Found</h2>
        <p style="color:#6C757D;margin-bottom:24px;">
            The page you are looking for does not exist or has been moved.<br>
            Ministry of Public Works — ProcureGov Tender Management System
        </p>
        <a href="${pageContext.request.contextPath}/login" class="btn btn-primary">Return to Login</a>
    </div>
</div>
</body>
</html>
