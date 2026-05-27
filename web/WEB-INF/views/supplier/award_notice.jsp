<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html>
<head>
    <title>Award Notice - ProcureGov</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
   
</head>
<body>
<jsp:include page="/WEB-INF/views/common/navbar.jsp"/>

<div class="container">
    <!-- Display messages from URL parameters -->
    <c:if test="${not empty param.message}">
        <div class="alert alert-success">${param.message}</div>
    </c:if>
    <c:if test="${not empty param.error}">
        <div class="alert alert-error">${param.error}</div>
    </c:if>
    <c:if test="${not empty error}">
        <div class="alert alert-error">${error}</div>
    </c:if>

    <div class="award-notice">
        <div class="notice-header">
            <h1>Ministry of Public Works</h1>
            <h2>Kingdom of Lesotho</h2>
            <h3>TENDER AWARD NOTICE</h3>
        </div>
        
        <div class="notice-body">
            <p>
                <strong>Tender Reference:</strong> 
                ${tender.referenceNumber}
            </p>
            <p>
                <strong>Tender Title:</strong> 
                ${tender.title}
            </p>
            <p>
                <strong>Award Date:</strong> 
                <fmt:formatDate value="${award.awardDate}" pattern="dd/MM/yyyy"/>
            </p>
            <p>
                <strong>Winning Supplier:</strong> 
                ${winningSupplier.fullName}
            </p>
            <p>
                <strong>Awarded Amount:</strong> 
                M <fmt:formatNumber value="${award.awardedValue}" type="number" minFractionDigits="2" maxFractionDigits="2"/>
            </p>
            <p>
                <strong>Justification:</strong> 
                ${award.justification}
            </p>
        </div>
        
        <div class="notice-footer">
            <p>Issued by: Procurement Office</p>
            <p>Ministry of Public Works, Maseru, Lesotho</p>
            <p><small>This is an official government document. Please retain for your records.</small></p>
        </div>
    </div>
    
    <a href="${pageContext.request.contextPath}/supplier/dashboard" class="btn-primary">
        ← Back to Dashboard
    </a>
</div>

</body>
</html>