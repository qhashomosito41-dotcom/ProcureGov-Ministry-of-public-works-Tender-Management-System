<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c"   uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Evaluation Panel — ProcureGov</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<jsp:include page="/WEB-INF/views/common/navbar.jsp"/>
<div class="page-wrapper">
    <nav class="sidebar">
        <div class="sidebar-heading">Navigation</div>
        <c:choose>
            <c:when test="${sessionScope.userRole == 'PROCUREMENT_OFFICER'}">
                <a href="${pageContext.request.contextPath}/officer/dashboard">&#127968; Dashboard</a>
            </c:when>
            <c:otherwise>
                <a href="${pageContext.request.contextPath}/committee/dashboard">&#127968; Dashboard</a>
            </c:otherwise>
        </c:choose>
        <a href="${pageContext.request.contextPath}/tender/list">&#128196; All Tenders</a>
    </nav>
    <main class="main-content">
        <div class="breadcrumb">
            <a href="${pageContext.request.contextPath}/committee/dashboard">Dashboard</a>
            <span>/</span> Evaluation Panel
        </div>

        <div class="page-header">
            <h1 class="page-title">Evaluation Panel <small>${tender.referenceNumber}</small></h1>
        </div>

        <c:if test="${not empty param.message}">
            <div class="alert alert-success">${param.message}</div>
        </c:if>
        <c:if test="${not empty param.error}">
            <div class="alert alert-error">${param.error}</div>
        </c:if>

        <div class="card" style="margin-bottom:16px;">
            <div class="card-header">Tender: ${tender.title}</div>
            <div class="card-body">
                <p><strong>Status:</strong> <span class="badge badge-under-eval">${tender.status}</span></p>
                <p style="margin-top:8px;font-size:12px;color:#6c757d;">
                    <strong>Scoring Formula:</strong>
                    Price Score (40%) = (Lowest Bid / This Bid) &times; 100 &nbsp;|&nbsp;
                    Technical Score (35%) = Your entry (0&ndash;100) &nbsp;|&nbsp;
                    Delivery Score (25%) = (Shortest Days / This Bid Days) &times; 100
                </p>
            </div>
        </div>

        <c:if test="${not hasSubmittedAll}">
            <div class="alert alert-warning" style="font-size:12px;">
                &#9888; You have not yet scored all bids. Other evaluators' scores are hidden until you submit all your scores.
            </div>
        </c:if>

        <%-- Score each bid --%>
        <c:forEach var="bid" items="${bids}">
            <div class="card" style="margin-bottom:20px;">
                <div class="card-header">
                    Bid from: <strong>${bid.supplierName}</strong>
                    &nbsp;|&nbsp; Amount: M <fmt:formatNumber value="${bid.bidAmount}" minFractionDigits="2" maxFractionDigits="2"/>
                    &nbsp;|&nbsp; Delivery: ${bid.deliveryDays} days
                </div>
                <div class="card-body">
                    <p style="font-size:12px;margin-bottom:12px;color:#6c757d;">
                        <strong>Technical Statement:</strong> ${bid.technicalStatement}
                    </p>

                    <c:set var="existingScore" value="${myScores[bid.bidId]}"/>

                    <c:choose>
                        <c:when test="${not empty existingScore}">
                            <%-- Already scored — show existing scores --%>
                            <div class="score-grid">
                                <div class="score-box">
                                    <div class="score-label">Price Score</div>
                                    <div class="score-value">
                                        <fmt:formatNumber value="${existingScore.priceScore}" minFractionDigits="2" maxFractionDigits="2"/>
                                    </div>
                                    <div class="score-weight">Weight: 40%</div>
                                </div>
                                <div class="score-box">
                                    <div class="score-label">Technical Score</div>
                                    <div class="score-value">
                                        <fmt:formatNumber value="${existingScore.technicalScore}" minFractionDigits="2" maxFractionDigits="2"/>
                                    </div>
                                    <div class="score-weight">Weight: 35% (your entry)</div>
                                </div>
                                <div class="score-box">
                                    <div class="score-label">Delivery Score</div>
                                    <div class="score-value">
                                        <fmt:formatNumber value="${existingScore.deliveryScore}" minFractionDigits="2" maxFractionDigits="2"/>
                                    </div>
                                    <div class="score-weight">Weight: 25%</div>
                                </div>
                            </div>
                            <div style="margin-top:12px;background:#EEF3FB;padding:10px 16px;border-radius:6px;">
                                <strong>Your Weighted Total:</strong>
                                <span style="font-size:20px;font-weight:700;color:#003580;margin-left:12px;">
                                    <fmt:formatNumber value="${existingScore.weightedTotal}" minFractionDigits="2" maxFractionDigits="2"/>
                                </span>

                                <%-- Show final averaged score if all have scored --%>
                                <c:if test="${hasSubmittedAll and not empty finalScores[bid.bidId]}">
                                    &nbsp;&nbsp;|&nbsp;&nbsp;<strong>Final (Avg) Score:</strong>
                                    <span style="font-size:20px;font-weight:700;color:#006633;margin-left:8px;">
                                        <fmt:formatNumber value="${finalScores[bid.bidId]}" minFractionDigits="2" maxFractionDigits="2"/>
                                    </span>
                                </c:if>
                            </div>
                        </c:when>
                        <c:otherwise>
                            <%-- Not yet scored — show entry form --%>
                            <form method="post" action="${pageContext.request.contextPath}/evaluation">
                                <input type="hidden" name="tenderId" value="${tender.tenderId}">
                                <input type="hidden" name="bidId"    value="${bid.bidId}">

                                <div class="form-group">
                                    <label class="form-label" for="tech_${bid.bidId}">
                                        Technical Compliance Score (0 &ndash; 100) <span class="required">*</span>
                                    </label>
                                    <input type="number" id="tech_${bid.bidId}" name="technicalScore"
                                           class="form-control" min="0" max="100" step="0.01"
                                           placeholder="Enter score between 0 and 100" required
                                           style="max-width:220px;">
                                    <div class="form-text">
                                        Price and Delivery scores are computed automatically by the system.
                                    </div>
                                </div>
                                <button type="submit" class="btn btn-primary btn-sm">Submit Score</button>
                            </form>
                        </c:otherwise>
                    </c:choose>
                </div>
            </div>
        </c:forEach>

        <c:if test="${empty bids}">
            <div class="empty-state">
                <div class="empty-icon">&#128203;</div>
                <p>No bids have been submitted for this tender.</p>
            </div>
        </c:if>

    </main>
</div>
<footer>ProcureGov &mdash; Ministry of Public Works, Kingdom of Lesotho &copy; 2026</footer>
</body>
</html>
