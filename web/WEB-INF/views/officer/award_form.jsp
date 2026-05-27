<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c"   uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Award Contract — ProcureGov</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<jsp:include page="/WEB-INF/views/common/navbar.jsp"/>
<div class="page-wrapper">
    <nav class="sidebar">
        <div class="sidebar-heading">Navigation</div>
        <a href="${pageContext.request.contextPath}/officer/dashboard">&#127968; Dashboard</a>
        <a href="${pageContext.request.contextPath}/tender/list">&#128196; All Tenders</a>
    </nav>
    <main class="main-content">
        <div class="breadcrumb">
            <a href="${pageContext.request.contextPath}/officer/dashboard">Dashboard</a>
            <span>/</span> Award Contract
        </div>
        <div class="page-header">
            <h1 class="page-title">Award Contract <small>${tender.referenceNumber}</small></h1>
        </div>
        <c:if test="${not empty param.error}">
            <div class="alert alert-error">${param.error}</div>
        </c:if>

        <div class="card" style="margin-bottom:20px;">
            <div class="card-header">Tender: ${tender.title}</div>
            <div class="card-body">
                <p><strong>Reference:</strong> ${tender.referenceNumber}</p>
                <p><strong>Category:</strong> ${tender.category}</p>
                <p><strong>Status:</strong> <span class="badge badge-evaluated">Evaluated</span></p>
            </div>
        </div>

        <div class="card">
            <div class="card-header">Ranked Bid Leaderboard &mdash; Select Winning Bid</div>
            <div class="card-body" style="padding:0;">
                <div class="table-responsive">
                    <table>
                        <thead>
                            <tr>
                                <th>Rank</th>
                                <th>Supplier</th>
                                <th>Bid Amount (M)</th>
                                <th>Delivery (Days)</th>
                                <th>Final Score</th>
                                <th>Select</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:set var="rank" value="1"/>
                            <c:forEach var="bid" items="${bids}">
                                <tr <c:if test="${rank == 1}">style="background:#FFFDE7;"</c:if>>
                                    <td>
                                        <c:choose>
                                            <c:when test="${rank == 1}">&#127942; 1st</c:when>
                                            <c:when test="${rank == 2}">&#129353; 2nd</c:when>
                                            <c:when test="${rank == 3}">&#129354; 3rd</c:when>
                                            <c:otherwise>${rank}th</c:otherwise>
                                        </c:choose>
                                    </td>
                                    <td>${bid.supplierName}</td>
                                    <td>
                                        <fmt:formatNumber value="${bid.bidAmount}" type="number" minFractionDigits="2" maxFractionDigits="2"/>
                                    </td>
                                    <td>${bid.deliveryDays}</td>
                                    <td>
                                        <strong>
                                            <fmt:formatNumber value="${finalScores[bid.bidId]}" minFractionDigits="2" maxFractionDigits="2"/>
                                        </strong>
                                    </td>
                                    <td>
                                        <input type="radio" name="selectedBid" value="${bid.bidId}"
                                               <c:if test="${rank == 1}">checked</c:if>
                                               id="bid_${bid.bidId}"
                                               data-amount="${bid.bidAmount}"
                                               onchange="selectBid(this)">
                                        <label for="bid_${bid.bidId}" style="cursor:pointer;">Select</label>
                                    </td>
                                </tr>
                                <c:set var="rank" value="${rank + 1}"/>
                            </c:forEach>
                        </tbody>
                    </table>
                </div>
            </div>
        </div>

        <div class="card">
            <div class="card-header">Award Details</div>
            <div class="card-body">
                <form method="post" action="${pageContext.request.contextPath}/award">
                    <input type="hidden" name="tenderId" value="${tender.tenderId}">
                    <input type="hidden" name="winningBidId" id="winningBidId" value="${bids[0].bidId}">

                    <div class="form-group">
                        <label class="form-label">Selected Winning Supplier</label>
                        <input type="text" id="selectedSupplierDisplay" class="form-control" readonly
                               value="${bids[0].supplierName}">
                    </div>

                    <div class="form-group">
                        <label class="form-label" for="awardedValue">Awarded Contract Value (Maloti) <span class="required">*</span></label>
                        <input type="number" id="awardedValue" name="awardedValue" class="form-control"
                               placeholder="Enter awarded contract value" step="0.01" min="0" required
                               value="${bids[0].bidAmount}">
                    </div>

                    <div class="form-group">
                        <label class="form-label" for="justification">Award Justification <span class="required">*</span></label>
                        <textarea id="justification" name="justification" class="form-control" rows="4"
                                  placeholder="Briefly state the basis for this award decision..." required></textarea>
                    </div>

                    <div style="display:flex;gap:12px;">
                        <button type="submit" class="btn btn-success"
                                onclick="return confirm('Are you sure you want to award this contract? This action cannot be undone.')">
                            &#127942; Confirm Award
                        </button>
                        <a href="${pageContext.request.contextPath}/officer/dashboard" class="btn btn-secondary">Cancel</a>
                    </div>
                </form>
            </div>
        </div>
    </main>
</div>
<footer>ProcureGov &mdash; Ministry of Public Works, Kingdom of Lesotho &copy; 2026</footer>
<script>
// Map bid IDs to supplier names for dynamic display
const bidData = {};
<c:forEach var="bid" items="${bids}">
bidData['${bid.bidId}'] = { name: '${bid.supplierName}', amount: '${bid.bidAmount}' };
</c:forEach>

document.querySelectorAll('input[name="selectedBid"]').forEach(function(radio) {
    radio.addEventListener('change', function() {
        selectBid(this);
    });
});

function selectBid(radio) {
    const bidId = radio.value;
    document.getElementById('winningBidId').value = bidId;
    document.getElementById('selectedSupplierDisplay').value = bidData[bidId].name;
    document.getElementById('awardedValue').value = bidData[bidId].amount;
}
</script>
</body>
</html>
