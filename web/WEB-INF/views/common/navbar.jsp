<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%-- navbar.jsp - Shared navigation bar included on all authenticated pages --%>
<nav class="navbar">
    <a class="navbar-brand" href="${pageContext.request.contextPath}/">Procure<span>Gov</span></a>
    <div class="navbar-right">
        <span class="user-info">Welcome, <strong>${sessionScope.userName}</strong></span>
        <span class="role-badge">
            <c:choose>
                <c:when test="${sessionScope.userRole == 'SUPPLIER'}">Supplier</c:when>
                <c:when test="${sessionScope.userRole == 'PROCUREMENT_OFFICER'}">Procurement Officer</c:when>
                <c:when test="${sessionScope.userRole == 'EVALUATION_COMMITTEE_MEMBER'}">Committee Member</c:when>
                <c:otherwise>${sessionScope.userRole}</c:otherwise>
            </c:choose>
        </span>
        <a href="${pageContext.request.contextPath}/logout" class="btn-logout">Logout</a>
    </div>
</nav>
