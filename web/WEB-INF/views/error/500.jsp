<%@ page contentType="text/html;charset=UTF-8" language="java" isErrorPage="true" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>System Error — ProcureGov</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body style="background:#F4F6F9;">
<div style="display:flex;align-items:center;justify-content:center;min-height:100vh;padding:24px;">
    <div style="text-align:center;max-width:700px;padding:40px;">
        <div style="font-size:80px;color:#DEE2E6;">500</div>
        <h2 style="font-size:22px;color:#C0002A;margin-bottom:12px;">System Error</h2>
        <p style="color:#6C757D;margin-bottom:24px;">
            A system error occurred. Our technical team has been notified.<br>
            Please try again later or contact the ICT Directorate if the problem persists.<br><br>
            <em>Ministry of Public Works — ProcureGov Tender Management System</em>
        </p>

        <%-- Developer detail block — shows the real exception so you can debug --%>
        <% if (exception != null) { %>
        <div style="background:#fff3cd;border:1px solid #ffc107;border-radius:6px;padding:16px;text-align:left;margin-bottom:20px;font-size:12px;">
            <strong style="color:#856404;">Developer Info (remove before production):</strong><br><br>
            <strong>Exception:</strong> <%= exception.getClass().getName() %><br>
            <strong>Message:</strong> <%= exception.getMessage() %><br><br>
            <strong>Stack Trace:</strong><br>
            <pre style="white-space:pre-wrap;font-size:11px;color:#555;max-height:300px;overflow-y:auto;"><%
                java.io.StringWriter sw = new java.io.StringWriter();
                exception.printStackTrace(new java.io.PrintWriter(sw));
                out.print(sw.toString());
            %></pre>
        </div>
        <% } %>

        <a href="${pageContext.request.contextPath}/login" class="btn btn-primary">Return to Login</a>
    </div>
</div>
</body>
</html>
