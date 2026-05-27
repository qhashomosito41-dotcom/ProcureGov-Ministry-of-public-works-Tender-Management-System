<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Supplier Registration — ProcureGov</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<div class="auth-page">
    <div class="auth-card" style="max-width:520px;">
        <div class="auth-logo">
            <img src="${pageContext.request.contextPath}/images/logo.jpg" alt="ProcureGov Logo" class="auth-logo-img">
            <h1>Procure<span>Gov</span></h1>
            <p>Ministry of Public Works &mdash; Kingdom of Lesotho</p>
        </div>

        <c:if test="${not empty error}">
            <div class="alert alert-error">${error}</div>
        </c:if>

        <h2 class="auth-title">Supplier Registration</h2>
        <p style="font-size:12px;color:#6c757d;margin-bottom:18px;">
            All fields are mandatory. Your registration number will be auto-generated.
        </p>

        <form method="post" action="${pageContext.request.contextPath}/register">
            <div class="form-group">
                <label class="form-label" for="fullName">Company / Individual Name <span class="required">*</span></label>
                <input type="text" id="fullName" name="fullName" class="form-control"
                       placeholder="e.g. Bokang Constructions Ltd" required
                       value="${param.fullName}">
            </div>
            <div class="form-group">
                <label class="form-label" for="email">Email Address <span class="required">*</span></label>
                <input type="email" id="email" name="email" class="form-control"
                       placeholder="company@example.co.ls" required
                       value="${param.email}">
            </div>
            <div class="form-group">
                <label class="form-label" for="physicalAddress">Physical Address <span class="required">*</span></label>
                <input type="text" id="physicalAddress" name="physicalAddress" class="form-control"
                       placeholder="Street, City, District" required
                       value="${param.physicalAddress}">
            </div>
            <div class="form-group">
                <label class="form-label" for="contactNumber">Contact Number <span class="required">*</span></label>
                <input type="tel" id="contactNumber" name="contactNumber" class="form-control"
                       placeholder="+266 5XXX XXXX" required
                       value="${param.contactNumber}">
            </div>
            <div class="form-group">
                <label class="form-label" for="password">Password <span class="required">*</span></label>
                <input type="password" id="password" name="password" class="form-control"
                       placeholder="Minimum 8 characters" required minlength="8">
            </div>
            <div class="form-group">
                <label class="form-label" for="confirmPassword">Confirm Password <span class="required">*</span></label>
                <input type="password" id="confirmPassword" name="confirmPassword" class="form-control"
                       placeholder="Repeat your password" required>
            </div>
            <button type="submit" class="btn btn-primary" style="width:100%;padding:10px;">
                Create Account
            </button>
        </form>

        <p style="margin-top:16px;text-align:center;font-size:13px;">
            Already registered? <a href="${pageContext.request.contextPath}/login">Sign in</a>
        </p>
    </div>
</div>
<script>
document.querySelector('form').addEventListener('submit', function(e) {
    const pw  = document.getElementById('password').value;
    const cpw = document.getElementById('confirmPassword').value;
    if (pw !== cpw) {
        e.preventDefault();
        alert('Passwords do not match.');
    }
});
</script>
</body>
</html>