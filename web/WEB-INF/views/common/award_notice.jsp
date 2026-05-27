<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c"   uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Award Notice — ${award.tenderReference} — ProcureGov</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<jsp:include page="/WEB-INF/views/common/navbar.jsp"/>
<div class="page-wrapper">
    <nav class="sidebar">
        <div class="sidebar-heading">Navigation</div>
        <c:choose>
            <c:when test="${sessionScope.userRole == 'SUPPLIER'}">
                <a href="${pageContext.request.contextPath}/supplier/dashboard">&#127968; Dashboard</a>
            </c:when>
            <c:otherwise>
                <a href="${pageContext.request.contextPath}/officer/dashboard">&#127968; Dashboard</a>
            </c:otherwise>
        </c:choose>
        <a href="${pageContext.request.contextPath}/tender/list">&#128196; All Tenders</a>
    </nav>
    <main class="main-content">
        <div class="breadcrumb">
            <a href="${pageContext.request.contextPath}/tender/list">Tenders</a>
            <span>/</span> Award Notice
        </div>

        <c:if test="${not empty param.message}">
            <div class="alert alert-success">${param.message}</div>
        </c:if>

        <c:choose>
            <c:when test="${not empty award}">
                <div class="award-notice">
                    <h2>&#127942; Contract Award Notice</h2>

                    <div class="detail-row">
                        <div class="detail-label">Issuing Authority</div>
                        <div>Ministry of Public Works, Kingdom of Lesotho</div>
                    </div>
                    <div class="detail-row">
                        <div class="detail-label">Tender Reference</div>
                        <div><strong>${award.tenderReference}</strong></div>
                    </div>
                    <div class="detail-row">
                        <div class="detail-label">Tender Title</div>
                        <div>${award.tenderTitle}</div>
                    </div>
                    <div class="detail-row">
                        <div class="detail-label">Awarded Supplier</div>
                        <div><strong>${award.supplierName}</strong></div>
                    </div>
                    <div class="detail-row">
                        <div class="detail-label">Contract Value (M)</div>
                        <div><strong>M <fmt:formatNumber value="${award.awardedValue}" type="number" minFractionDigits="2" maxFractionDigits="2"/></strong></div>
                    </div>
                    <div class="detail-row">
                        <div class="detail-label">Award Date</div>
                        <div>${award.awardDate}</div>
                    </div>
                    <div class="detail-row">
                        <div class="detail-label">Authorised By</div>
                        <div>${award.awardedByName} — Procurement Officer, Ministry of Public Works</div>
                    </div>
                    <div class="detail-row">
                        <div class="detail-label">Justification</div>
                        <div>${award.justification}</div>
                    </div>

                    <div style="margin-top:24px;font-size:11px;color:#888;text-align:center;border-top:1px solid #ddd;padding-top:12px;">
                        This notice is issued pursuant to the Public Procurement Regulations of the Kingdom of Lesotho.
                        Unsuccessful bidders may request a debriefing by contacting the Procurement Directorate.
                    </div>
                </div>

                <div style="text-align:center;margin-top:20px;">
                    <a href="${pageContext.request.contextPath}/tender/list" class="btn btn-secondary">Back to Tenders</a>
                </div>
            </c:when>
            <c:otherwise>
                <div class="empty-state">
                    <div class="empty-icon">&#9940;</div>
                    <p>Award notice not found or this tender has not yet been awarded.</p>
                    <a href="${pageContext.request.contextPath}/tender/list" class="btn btn-secondary" style="margin-top:12px;">Back to Tenders</a>
                </div>
            </c:otherwise>
        </c:choose>
    </main>
</div>
<footer>ProcureGov &mdash; Ministry of Public Works, Kingdom of Lesotho &copy; 2026</footer>
</body>
</html>
