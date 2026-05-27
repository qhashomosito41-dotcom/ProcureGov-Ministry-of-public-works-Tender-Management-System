<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c"   uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="fn"  uri="http://java.sun.com/jsp/jstl/functions" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Supplier Dashboard — ProcureGov</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>

<body>
<jsp:include page="/WEB-INF/views/common/navbar.jsp"/>

<div class="page-wrapper">

    <nav class="sidebar">
        <div class="sidebar-logo">
            <img src="${pageContext.request.contextPath}/images/logo.jpg" alt="ProcureGov Logo" class="sidebar-logo-img">
        </div>
        <div class="sidebar-heading">Navigation</div>
        <a href="${pageContext.request.contextPath}/supplier/dashboard" class="active">🏡 My Dashboard</a>
        <a href="${pageContext.request.contextPath}/tender/list">📄 Browse Tenders</a>
    </nav>

    <main class="main-content">

        <div class="page-header">
            <h1 class="page-title">Supplier Dashboard</h1>
        </div>

        <!-- Messages -->
        <c:if test="${not empty param.message}">
            <div class="alert alert-success">${param.message}</div>
        </c:if>

        <c:if test="${not empty param.error}">
            <div class="alert alert-error">${param.error}</div>
        </c:if>

        <c:if test="${not empty error}">
            <div class="alert alert-error">${error}</div>
        </c:if>

        <!-- RULE BANNER -->
        <div class="info-banner">
            <div class="info-banner-icon">📋</div>
            <div class="info-banner-content">
                <strong>One Bid Per Tender Rule</strong><br>
                You may only submit one bid per tender. Duplicate bids are blocked automatically.
            </div>
        </div>

        <!-- ================= OPEN TENDERS ================= -->
        <div class="card">
            <div class="card-header">📢 Open Tenders</div>

            <div class="card-body" style="padding:0;">

                <c:choose>
                    <c:when test="${empty openTenders}">
                        <div class="empty-state">
                            <p>No open tenders available.</p>
                        </div>
                    </c:when>

                    <c:otherwise>
                        <div class="table-responsive">
                            <table class="data-table">
                                <thead>
                                <tr>
                                    <th>Reference</th>
                                    <th>Title</th>
                                    <th>Category</th>
                                    <th>Value (M)</th>
                                    <th>Closing Date</th>
                                    <th>Status</th>
                                    <th>Action</th>
                                </tr>
                                </thead>

                                <tbody>
                                <c:forEach var="t" items="${openTenders}">

                                    <c:set var="alreadyBid" value="false"/>

                                    <c:forEach var="bid" items="${myBids}">
                                        <c:if test="${bid.tenderId == t.tenderId}">
                                            <c:set var="alreadyBid" value="true"/>
                                        </c:if>
                                    </c:forEach>

                                    <tr <c:if test="${alreadyBid}">class="already-bid-row"</c:if>>

                                        <td><strong>${t.referenceNumber}</strong></td>
                                        <td>${t.title}</td>
                                        <td>${t.category}</td>

                                        <td>
                                            <fmt:formatNumber value="${t.estimatedValue}"
                                                              type="number"
                                                              minFractionDigits="2"
                                                              maxFractionDigits="2"/>
                                        </td>

                                        <!-- ✅ FIXED: NO LocalDateTime JSTL -->
                                        <td>
                                            ${t.closingDatetimeFormatted}

                                            <c:if test="${t.closed}">
                                                <span class="badge badge-danger">Closed</span>
                                            </c:if>

                                            <c:if test="${t.closingSoon}">
                                                <span class="badge badge-warning">Closing Soon</span>
                                            </c:if>
                                        </td>

                                        <td>
                                            <c:choose>
                                                <c:when test="${t.status == 'Open'}">
                                                    <span class="badge badge-success">Open</span>
                                                </c:when>
                                                <c:otherwise>
                                                    <span class="badge badge-secondary">${t.status}</span>
                                                </c:otherwise>
                                            </c:choose>
                                        </td>

                                        <td>
                                            <c:choose>
                                                <c:when test="${alreadyBid}">
                                                    <span class="badge badge-warning">Already Submitted</span>
                                                </c:when>

                                                <c:when test="${t.acceptingBids}">
                                                    <a class="btn btn-primary btn-sm"
                                                       href="${pageContext.request.contextPath}/tender/detail?id=${t.tenderId}">
                                                        📝 Submit Bid
                                                    </a>
                                                </c:when>

                                                <c:otherwise>
                                                    <span class="badge badge-secondary">Closed</span>
                                                </c:otherwise>
                                            </c:choose>
                                        </td>

                                    </tr>
                                </c:forEach>
                                </tbody>
                            </table>
                        </div>
                    </c:otherwise>
                </c:choose>

            </div>
        </div>

        <!-- ================= MY BIDS ================= -->
        <div class="card">
            <div class="card-header">📋 My Bids</div>

            <div class="card-body" style="padding:0;">

                <c:choose>

                    <c:when test="${empty myBids}">
                        <div class="empty-state">
                            <p>No bids submitted yet.</p>
                        </div>
                    </c:when>

                    <c:otherwise>

                        <table class="data-table">
                            <thead>
                            <tr>
                                <th>Reference</th>
                                <th>Title</th>
                                <th>Amount</th>
                                <th>Submitted</th>
                                <th>Delivery</th>
                                <th>Status</th>
                            </tr>
                            </thead>

                            <tbody>
                            <c:forEach var="bid" items="${myBids}">
                                <tr>
                                    <td><strong>${bid.tenderReference}</strong></td>
                                    <td>${bid.tenderTitle}</td>

                                    <td>
                                        <fmt:formatNumber value="${bid.bidAmount}"
                                                          type="number"
                                                          minFractionDigits="2"
                                                          maxFractionDigits="2"/>
                                    </td>

                                    <!-- ✅ FIXED -->
                                    <td>${bid.formattedSubmittedAt}</td>

                                    <td>${bid.deliveryDays} days</td>

                                    <td>
                                        <c:choose>
                                            <c:when test="${bid.status == 'Awarded'}">
                                                🏆 Awarded
                                            </c:when>
                                            <c:when test="${bid.status == 'Not Awarded'}">
                                                ❌ Not Awarded
                                            </c:when>
                                            <c:otherwise>
                                                ${bid.status}
                                            </c:otherwise>
                                        </c:choose>
                                    </td>

                                </tr>
                            </c:forEach>
                            </tbody>

                        </table>

                        <div style="padding:10px;font-size:12px;">
                            Total bids: ${fn:length(myBids)}
                        </div>

                    </c:otherwise>

                </c:choose>

            </div>
        </div>

    </main>
</div>

<footer>
    ProcureGov — Ministry of Public Works, Kingdom of Lesotho © 2026
</footer>

<script>
document.addEventListener("DOMContentLoaded", function () {
    document.querySelectorAll(".already-bid-row")
        .forEach(row => row.style.backgroundColor = "#fff3cd");
});
</script>

</body>
</html>