<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c"   uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Officer Dashboard — ProcureGov</title>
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
        <a href="${pageContext.request.contextPath}/officer/dashboard" class="active">🏠 Dashboard</a>
        <a href="${pageContext.request.contextPath}/tender/create">➕ Create Tender</a>
        <a href="${pageContext.request.contextPath}/tender/list">📄 All Tenders</a>
        <div class="sidebar-heading" style="margin-top:16px;">Evaluation</div>
        <a href="${pageContext.request.contextPath}/tender/list?status=Under+Evaluation">✅ Evaluate Bids</a>
        <a href="${pageContext.request.contextPath}/tender/list?status=Evaluated">🏆 Award Contracts</a>
    </nav>
    <main class="main-content">
        <div class="page-header">
            <h1 class="page-title">Procurement Officer Dashboard</h1>
            <a href="${pageContext.request.contextPath}/tender/create" class="btn btn-primary">+ New Tender</a>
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

        <%-- Stats row --%>
        <div class="stats-row">
            <div class="stat-card">
                <div class="stat-number">
                    <c:set var="draftCount" value="0"/>
                    <c:forEach var="t" items="${tenders}">
                        <c:if test="${t.status == 'Draft'}"><c:set var="draftCount" value="${draftCount + 1}"/></c:if>
                    </c:forEach>
                    ${draftCount}
                </div>
                <div class="stat-label">Draft</div>
            </div>
            <div class="stat-card">
                <div class="stat-number">
                    <c:set var="openCount" value="0"/>
                    <c:forEach var="t" items="${tenders}">
                        <c:if test="${t.status == 'Open'}"><c:set var="openCount" value="${openCount + 1}"/></c:if>
                    </c:forEach>
                    ${openCount}
                </div>
                <div class="stat-label">Open</div>
            </div>
            <div class="stat-card">
                <div class="stat-number">
                    <c:set var="closedCount" value="0"/>
                    <c:forEach var="t" items="${tenders}">
                        <c:if test="${t.status == 'Closed'}"><c:set var="closedCount" value="${closedCount + 1}"/></c:if>
                    </c:forEach>
                    ${closedCount}
                </div>
                <div class="stat-label">Closed</div>
            </div>
            <div class="stat-card">
                <div class="stat-number">
                    <c:set var="underEvalCount" value="0"/>
                    <c:forEach var="t" items="${tenders}">
                        <c:if test="${t.status == 'Under Evaluation'}"><c:set var="underEvalCount" value="${underEvalCount + 1}"/></c:if>
                    </c:forEach>
                    ${underEvalCount}
                </div>
                <div class="stat-label">Under Eval</div>
            </div>
            <div class="stat-card">
                <div class="stat-number">
                    <c:set var="evaluatedCount" value="0"/>
                    <c:forEach var="t" items="${tenders}">
                        <c:if test="${t.status == 'Evaluated'}"><c:set var="evaluatedCount" value="${evaluatedCount + 1}"/></c:if>
                    </c:forEach>
                    ${evaluatedCount}
                </div>
                <div class="stat-label">Evaluated</div>
            </div>
            <div class="stat-card">
                <div class="stat-number">
                    <c:set var="awardedCount" value="0"/>
                    <c:forEach var="t" items="${tenders}">
                        <c:if test="${t.status == 'Awarded'}"><c:set var="awardedCount" value="${awardedCount + 1}"/></c:if>
                    </c:forEach>
                    ${awardedCount}
                </div>
                <div class="stat-label">Awarded</div>
            </div>
            <div class="stat-card">
                <div class="stat-number">${tenders.size()}</div>
                <div class="stat-label">Total Tenders</div>
            </div>
        </div>

        <%-- Tender Table --%>
        <div class="card">
            <div class="card-header">All Tenders</div>
            <div class="card-body" style="padding:0;">
                <c:choose>
                    <c:when test="${empty tenders}">
                        <div class="empty-state">
                            <div class="empty-icon">📄</div>
                            <p>No tenders yet. <a href="${pageContext.request.contextPath}/tender/create">Create your first tender</a></p>
                        </div>
                    </c:when>
                    <c:otherwise>
                        <div class="table-responsive">
                            <table class="table">
                                <thead>
                                    <tr>
                                        <th>Reference</th>
                                        <th>Title</th>
                                        <th>Category</th>
                                        <th>Closing Date</th>
                                        <th>Status</th>
                                        <th>Actions</th>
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
                                                    <c:when test="${not empty t.closingDatetime}">
                                                        ${t.closingDatetime.toString().replace('T', ' ')}
                                                    </c:when>
                                                    <c:otherwise>
                                                        <span class="text-muted">Not set</span>
                                                    </c:otherwise>
                                                </c:choose>
                                            </td>
                                            <td>
                                                <c:choose>
                                                    <c:when test="${t.status == 'Draft'}"><span class="badge badge-draft">Draft</span></c:when>
                                                    <c:when test="${t.status == 'Open'}"><span class="badge badge-open">Open</span></c:when>
                                                    <c:when test="${t.status == 'Closed'}"><span class="badge badge-closed">Closed</span></c:when>
                                                    <c:when test="${t.status == 'Under Evaluation'}"><span class="badge badge-under-eval">Under Evaluation</span></c:when>
                                                    <c:when test="${t.status == 'Evaluated'}"><span class="badge badge-evaluated">Evaluated</span></c:when>
                                                    <c:when test="${t.status == 'Awarded'}"><span class="badge badge-awarded">Awarded</span></c:when>
                                                    <c:otherwise><span class="badge">${t.status}</span></c:otherwise>
                                                </c:choose>
                                            </td>
                                            <td>
                                                <!-- View Button -->
                                                <a href="${pageContext.request.contextPath}/tender/detail?id=${t.tenderId}" class="btn btn-sm btn-secondary">View</a>
                                                
                                                <!-- DRAFT ACTIONS -->
                                                <c:if test="${t.status == 'Draft'}">
                                                    <a href="${pageContext.request.contextPath}/tender/create?id=${t.tenderId}" class="btn btn-sm btn-warning">Edit</a>
                                                    <form method="post" action="${pageContext.request.contextPath}/tender/status" style="display:inline">
                                                        <input type="hidden" name="tenderId" value="${t.tenderId}">
                                                        <input type="hidden" name="newStatus" value="Open">
                                                        <button type="submit" class="btn btn-sm btn-success" onclick="return confirm('Publish this tender? Bidding will open to suppliers.')">
                                                            Publish
                                                        </button>
                                                    </form>
                                                </c:if>
                                                
                                                <!-- CLOSED ACTIONS -->
                                                <c:if test="${t.status == 'Closed'}">
                                                    <form method="post" action="${pageContext.request.contextPath}/tender/status" style="display:inline">
                                                        <input type="hidden" name="tenderId" value="${t.tenderId}">
                                                        <input type="hidden" name="newStatus" value="Under Evaluation">
                                                        <button type="submit" class="btn btn-sm btn-primary" onclick="return confirm('Start evaluation for this tender?')">
                                                            Start Evaluation
                                                        </button>
                                                    </form>
                                                </c:if>
                                                
                                                <!-- UNDER EVALUATION ACTIONS -->
                                                <c:if test="${t.status == 'Under Evaluation'}">
                                                    <a href="${pageContext.request.contextPath}/evaluation?tenderId=${t.tenderId}" class="btn btn-sm btn-primary">Score Bids</a>
                                                </c:if>
                                                
                                                <!-- EVALUATED ACTIONS -->
                                                <c:if test="${t.status == 'Evaluated'}">
                                                    <a href="${pageContext.request.contextPath}/award?tenderId=${t.tenderId}" class="btn btn-sm btn-success">Award Contract</a>
                                                </c:if>
                                                
                                                <!-- AWARDED ACTIONS -->
                                                <c:if test="${t.status == 'Awarded'}">
                                                    <a href="${pageContext.request.contextPath}/award?tenderId=${t.tenderId}" class="btn btn-sm btn-secondary">View Award</a>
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