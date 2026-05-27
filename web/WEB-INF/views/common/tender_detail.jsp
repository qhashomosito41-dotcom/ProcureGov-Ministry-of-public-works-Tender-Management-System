<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c"   uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>${tender.referenceNumber} — ProcureGov</title>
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
                <a href="${pageContext.request.contextPath}/tender/list">&#128196; Browse Tenders</a>
            </c:when>
            <c:otherwise>
                <a href="${pageContext.request.contextPath}/officer/dashboard">&#127968; Dashboard</a>
                <a href="${pageContext.request.contextPath}/tender/list">&#128196; All Tenders</a>
            </c:otherwise>
        </c:choose>
    </nav>
    <main class="main-content">
        <div class="breadcrumb">
            <a href="${pageContext.request.contextPath}/tender/list">Tenders</a>
            <span>/</span> ${tender.referenceNumber}
        </div>

        <c:if test="${not empty error}">
            <div class="alert alert-error">${error}</div>
        </c:if>

        <c:if test="${not empty tender}">
            <div class="page-header">
                <h1 class="page-title">${tender.title}</h1>
                <c:choose>
                    <c:when test="${tender.status == 'Open'}"><span class="badge badge-open" style="font-size:14px;">Open</span></c:when>
                    <c:when test="${tender.status == 'Closed'}"><span class="badge badge-closed" style="font-size:14px;">Closed</span></c:when>
                    <c:when test="${tender.status == 'Awarded'}"><span class="badge badge-awarded" style="font-size:14px;">Awarded</span></c:when>
                    <c:otherwise><span class="badge badge-draft" style="font-size:14px;">${tender.status}</span></c:otherwise>
                </c:choose>
            </div>

            <div class="card">
                <div class="card-header">Tender Information</div>
                <div class="card-body">
                    <table style="width:100%;font-size:14px;border-collapse:collapse;">
                        <tr style="border-bottom:1px solid #eee;">
                            <td style="padding:10px 0;width:220px;font-weight:700;color:#6c757d;">Reference Number</td>
                            <td style="padding:10px 0;"><strong>${tender.referenceNumber}</strong></td>
                        </tr>
                        <tr style="border-bottom:1px solid #eee;">
                            <td style="padding:10px 0;font-weight:700;color:#6c757d;">Category</td>
                            <td style="padding:10px 0;">${tender.category}</td>
                        </tr>
                        <tr style="border-bottom:1px solid #eee;">
                            <td style="padding:10px 0;font-weight:700;color:#6c757d;">Estimated Value</td>
                            <td style="padding:10px 0;">M <fmt:formatNumber value="${tender.estimatedValue}" type="number" minFractionDigits="2" maxFractionDigits="2"/></td>
                        </tr>
                        <tr style="border-bottom:1px solid #eee;">
                            <td style="padding:10px 0;font-weight:700;color:#6c757d;">Closing Date &amp; Time</td>
                            <td style="padding:10px 0;">${tender.closingDatetime}</td>
                        </tr>
                        <tr style="border-bottom:1px solid #eee;">
                            <td style="padding:10px 0;font-weight:700;color:#6c757d;">Published By</td>
                            <td style="padding:10px 0;">${tender.createdByName}</td>
                        </tr>
                        <tr>
                            <td style="padding:10px 0;font-weight:700;color:#6c757d;">Description</td>
                            <td style="padding:10px 0;">${tender.description}</td>
                        </tr>
                    </table>
                </div>
            </div>

            <div style="display:flex;gap:12px;margin-top:4px;">
                <c:if test="${not empty tender.noticeFilePath}">
                    <a href="${pageContext.request.contextPath}/download?file=${tender.noticeFilePath}"
                       class="btn btn-outline" target="_blank">&#128196; Download Tender Notice</a>
                </c:if>

                <%-- Supplier: show bid button only if Open and not yet bid --%>
                <c:if test="${sessionScope.userRole == 'SUPPLIER'}">
                    <c:choose>
                        <c:when test="${tender.acceptingBids and not hasBid}">
                            <a href="${pageContext.request.contextPath}/bid/submit?tenderId=${tender.tenderId}"
                               class="btn btn-success">Submit Your Bid</a>
                        </c:when>
                        <c:when test="${hasBid}">
                            <div class="alert alert-info" style="margin:0;">You have already submitted a bid for this tender.</div>
                        </c:when>
                        <c:when test="${tender.status == 'Awarded'}">
                            <a href="${pageContext.request.contextPath}/award?tenderId=${tender.tenderId}"
                               class="btn btn-secondary">View Award Notice</a>
                        </c:when>
                    </c:choose>
                </c:if>

                <a href="${pageContext.request.contextPath}/tender/list" class="btn btn-secondary">Back to List</a>
            </div>
        </c:if>
    </main>
</div>
<footer>ProcureGov &mdash; Ministry of Public Works, Kingdom of Lesotho &copy; 2026</footer>
</body>
</html>
