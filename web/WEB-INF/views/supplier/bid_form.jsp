<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c"   uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Submit Bid — ProcureGov</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<jsp:include page="/WEB-INF/views/common/navbar.jsp"/>
<div class="page-wrapper">
    <nav class="sidebar">
        <div class="sidebar-heading">Navigation</div>
        <a href="${pageContext.request.contextPath}/supplier/dashboard">&#127968; My Dashboard</a>
        <a href="${pageContext.request.contextPath}/tender/list">&#128196; Browse Tenders</a>
    </nav>
    <main class="main-content">
        <div class="breadcrumb">
            <a href="${pageContext.request.contextPath}/supplier/dashboard">Dashboard</a>
            <span>/</span>
            <a href="${pageContext.request.contextPath}/tender/detail?id=${tender.tenderId}">Tender Detail</a>
            <span>/</span> Submit Bid
        </div>

        <div class="page-header">
            <h1 class="page-title">Submit Bid</h1>
        </div>

        <c:if test="${not empty error}">
            <div class="alert alert-error">${error}</div>
        </c:if>

        <%-- Tender Summary --%>
        <div class="card" style="margin-bottom:20px;">
            <div class="card-header">Tender: ${tender.referenceNumber} — ${tender.title}</div>
            <div class="card-body">
                <table style="width:100%;font-size:13px;">
                    <tr>
                        <td style="width:200px;font-weight:700;color:#6c757d;">Category</td>
                        <td>${tender.category}</td>
                        <td style="width:200px;font-weight:700;color:#6c757d;">Estimated Value</td>
                        <td>M <fmt:formatNumber value="${tender.estimatedValue}" type="number" minFractionDigits="2" maxFractionDigits="2"/></td>
                    </tr>
                    <tr>
                        <td style="font-weight:700;color:#6c757d;">Closing Date &amp; Time</td>
                        <td>${tender.closingDatetime}</td>
                        <td style="font-weight:700;color:#6c757d;">Notice</td>
                        <td>
                            <c:if test="${not empty tender.noticeFilePath}">
                                <a href="${pageContext.request.contextPath}/download?file=${tender.noticeFilePath}" target="_blank" class="btn btn-sm btn-outline">Download Notice</a>
                            </c:if>
                        </td>
                    </tr>
                </table>
            </div>
        </div>

        <div class="card">
            <div class="card-header">Your Bid</div>
            <div class="card-body">
                <div class="alert alert-info" style="font-size:12px;">
                    &#9432; You may only submit <strong>one bid</strong> per tender.
                    Ensure all information is correct before submitting as you cannot edit your bid after submission.
                </div>

                <form method="post"
                      action="${pageContext.request.contextPath}/bid/submit"
                      enctype="multipart/form-data">
                    <input type="hidden" name="tenderId" value="${tender.tenderId}">

                    <div class="form-group">
                        <label class="form-label" for="bidAmount">Bid Amount (Maloti) <span class="required">*</span></label>
                        <input type="number" id="bidAmount" name="bidAmount" class="form-control"
                               placeholder="e.g. 4200000.00" step="0.01" min="1" required>
                    </div>

                    <div class="form-group">
                        <label class="form-label" for="technicalStatement">
                            Technical Compliance Statement <span class="required">*</span>
                        </label>
                        <textarea id="technicalStatement" name="technicalStatement" class="form-control"
                                  rows="5" maxlength="600" required
                                  placeholder="Describe how your bid complies with the technical requirements (max 600 characters)..."></textarea>
                        <div class="char-count"><span id="charCount">0</span> / 600 characters</div>
                    </div>

                    <div class="form-group">
                        <label class="form-label" for="deliveryDays">
                            Proposed Delivery Timeline (Days) <span class="required">*</span>
                        </label>
                        <input type="number" id="deliveryDays" name="deliveryDays" class="form-control"
                               placeholder="e.g. 180" min="1" required>
                        <div class="form-text">Enter the number of calendar days from contract signing to project completion.</div>
                    </div>

                    <div class="form-group">
                        <label class="form-label" for="bidDocument">
                            Supporting Document (PDF or DOCX, max 10 MB)
                        </label>
                        <input type="file" id="bidDocument" name="bidDocument" class="form-control"
                               accept=".pdf,.docx,.doc">
                    </div>

                    <div style="display:flex;gap:12px;margin-top:24px;">
                        <button type="submit" class="btn btn-success"
                                onclick="return confirm('Are you sure you want to submit this bid? You cannot edit it after submission.')">
                            Submit Bid
                        </button>
                        <a href="${pageContext.request.contextPath}/supplier/dashboard" class="btn btn-secondary">Cancel</a>
                    </div>
                </form>
            </div>
        </div>
    </main>
</div>
<footer>ProcureGov &mdash; Ministry of Public Works, Kingdom of Lesotho &copy; 2026</footer>
<script>
document.getElementById('technicalStatement').addEventListener('input', function() {
    document.getElementById('charCount').textContent = this.value.length;
});
</script>
</body>
</html>
