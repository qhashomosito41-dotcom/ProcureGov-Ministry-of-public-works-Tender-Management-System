<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c"   uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Committee Dashboard — ProcureGov</title>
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
        <a href="${pageContext.request.contextPath}/committee/dashboard" class="active">&#127968; Dashboard</a>
        <a href="${pageContext.request.contextPath}/tender/list?status=Closed">&#128196; Closed Tenders</a>
        <a href="${pageContext.request.contextPath}/tender/list?status=Under+Evaluation">&#9989; Under Evaluation</a>
    </nav>
    <main class="main-content">
        <div class="page-header">
            <h1 class="page-title">Evaluation Committee Dashboard</h1>
        </div>

        <c:if test="${not empty error}">
            <div class="alert alert-error">${error}</div>
        </c:if>

        <div class="alert alert-info" style="font-size:12px;">
            &#9432; You can only view and score bids for tenders in <strong>Closed</strong> or <strong>Under Evaluation</strong> status.
            Bid submission details from other evaluators are hidden until you have submitted your own scores.
        </div>

        <div class="card">
            <div class="card-header">Tenders Available for Evaluation</div>
            <div class="card-body" style="padding:0;">
                <c:choose>
                    <c:when test="${empty tenders}">
                        <div class="empty-state">
                            <div class="empty-icon">&#9989;</div>
                            <p>No tenders are currently available for evaluation.</p>
                        </div>
                    </c:when>
                    <c:otherwise>
                        <div class="table-responsive">
                            <table>
                                <thead>
                                    <tr>
                                        <th>Reference</th>
                                        <th>Title</th>
                                        <th>Category</th>
                                        <th>Status</th>
                                        <th>Action</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    <c:forEach var="t" items="${tenders}">
                                        <tr>
                                            <td><strong>${t.referenceNumber}</strong></td>
                                            <td>${t.title}</td>
                                            <td>${t.category}</td>
                                            <td>
                                                <c:choose>
                                                    <c:when test="${t.status == 'Closed'}"><span class="badge badge-closed">Closed</span></c:when>
                                                    <c:when test="${t.status == 'Under Evaluation'}"><span class="badge badge-under-eval">Under Evaluation</span></c:when>
                                                    <c:when test="${t.status == 'Evaluated'}"><span class="badge badge-evaluated">Evaluated</span></c:when>
                                                </c:choose>
                                            </td>
                                            <td>
                                                <c:if test="${t.status == 'Under Evaluation' or t.status == 'Evaluated'}">
                                                    <a href="${pageContext.request.contextPath}/evaluation?tenderId=${t.tenderId}"
                                                       class="btn btn-sm btn-primary">Score Bids</a>
                                                </c:if>
                                                <c:if test="${t.status == 'Closed'}">
                                                    <span style="font-size:12px;color:#6c757d;">Awaiting officer to start evaluation</span>
                                                </c:if>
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
    </main>
</div>
<footer>ProcureGov &mdash; Ministry of Public Works, Kingdom of Lesotho &copy; 2026</footer>
</body>
</html>