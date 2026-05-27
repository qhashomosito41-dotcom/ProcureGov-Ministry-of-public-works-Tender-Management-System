<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c"   uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>All Tenders — ProcureGov</title>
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
                <a href="${pageContext.request.contextPath}/tender/list" class="active">&#128196; Browse Tenders</a>
            </c:when>
            <c:when test="${sessionScope.userRole == 'PROCUREMENT_OFFICER'}">
                <a href="${pageContext.request.contextPath}/officer/dashboard">&#127968; Dashboard</a>
                <a href="${pageContext.request.contextPath}/tender/list" class="active">&#128196; All Tenders</a>
                <a href="${pageContext.request.contextPath}/tender/create">&#10133; Create Tender</a>
            </c:when>
            <c:otherwise>
                <a href="${pageContext.request.contextPath}/committee/dashboard">&#127968; Dashboard</a>
                <a href="${pageContext.request.contextPath}/tender/list" class="active">&#128196; All Tenders</a>
            </c:otherwise>
        </c:choose>
    </nav>
    <main class="main-content">
        <div class="page-header">
            <h1 class="page-title">Tender List</h1>
            <c:if test="${sessionScope.userRole == 'PROCUREMENT_OFFICER'}">
                <a href="${pageContext.request.contextPath}/tender/create" class="btn btn-primary">+ New Tender</a>
            </c:if>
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

        <%-- Filter Bar - uses JSTL only, no scriptlets --%>
        <form method="get" action="${pageContext.request.contextPath}/tender/list">
            <div class="filter-bar">
                <div class="form-group">
                    <label class="form-label">Filter by Status</label>
                    <select name="status" class="form-control" onchange="this.form.submit()">
                        <option value="">All Statuses</option>
                        <c:forEach var="st" items="${['Draft','Open','Closed','Under Evaluation','Evaluated','Awarded']}">
                            <option value="${st}" <c:if test="${selectedStatus == st}">selected</c:if>>${st}</option>
                        </c:forEach>
                    </select>
                </div>
                <div class="form-group">
                    <label class="form-label">Filter by Category</label>
                    <select name="category" class="form-control" onchange="this.form.submit()">
                        <option value="">All Categories</option>
                        <c:forEach var="cat" items="${['Construction','Roads','Electrical','Plumbing','General Services']}">
                            <option value="${cat}" <c:if test="${selectedCategory == cat}">selected</c:if>>${cat}</option>
                        </c:forEach>
                    </select>
                </div>
                <a href="${pageContext.request.contextPath}/tender/list" class="btn btn-secondary btn-sm" style="margin-bottom:0;align-self:flex-end;">Clear Filters</a>
            </div>
        </form>

        <div class="card">
            <div class="card-body" style="padding:0;">
                <c:choose>
                    <c:when test="${empty tenders}">
                        <div class="empty-state">
                            <div class="empty-icon">&#128196;</div>
                            <p>No tenders found matching your criteria.</p>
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
                                        <th>Est. Value (M)</th>
                                        <th>Closing</th>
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
                                            <td><fmt:formatNumber value="${t.estimatedValue}" type="number" minFractionDigits="2" maxFractionDigits="2"/></td>
                                            <td>${t.closingDatetime}</td>
                                            <td>
                                                <c:choose>
                                                    <c:when test="${t.status == 'Draft'}"><span class="badge badge-draft">Draft</span></c:when>
                                                    <c:when test="${t.status == 'Open'}"><span class="badge badge-open">Open</span></c:when>
                                                    <c:when test="${t.status == 'Closed'}"><span class="badge badge-closed">Closed</span></c:when>
                                                    <c:when test="${t.status == 'Under Evaluation'}"><span class="badge badge-under-eval">Under Evaluation</span></c:when>
                                                    <c:when test="${t.status == 'Evaluated'}"><span class="badge badge-evaluated">Evaluated</span></c:when>
                                                    <c:when test="${t.status == 'Awarded'}"><span class="badge badge-awarded">Awarded</span></c:when>
                                                </c:choose>
                                            </td>
                                            <td>
                                                <a href="${pageContext.request.contextPath}/tender/detail?id=${t.tenderId}" class="btn btn-sm btn-secondary">View</a>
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
