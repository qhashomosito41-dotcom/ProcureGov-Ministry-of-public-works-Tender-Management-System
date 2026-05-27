package com.procuregov.beans;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * BidBean — encapsulates supplier bid data
 */
public class BidBean implements Serializable {

    private static final long serialVersionUID = 1L;

    private int bidId;
    private int tenderId;
    private String tenderTitle;
    private String tenderReference;
    private String tenderStatus;
    private int supplierId;
    private String supplierName;

    private BigDecimal bidAmount;
    private String technicalStatement;
    private int deliveryDays;
    private String documentFilePath;

    private String status;
    private LocalDateTime submittedAt;

    private double finalScore;

    // ================= FORMATTER =================
    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    // ================= CLEAN JSP DISPLAY =================
    public String getFormattedSubmittedAt() {
        return submittedAt == null ? "" :
                submittedAt.format(FORMATTER);
    }

    // ================= BUSINESS LOGIC =================

    public boolean isAwarded() {
        return "Awarded".equalsIgnoreCase(status);
    }

    public boolean isNotAwarded() {
        return "Not Awarded".equalsIgnoreCase(status);
    }

    public boolean isUnderEvaluation() {
        return "Under Evaluation".equalsIgnoreCase(status);
    }

    public boolean isSubmitted() {
        return "Submitted".equalsIgnoreCase(status);
    }

    // ================= GETTERS & SETTERS =================

    public int getBidId() { return bidId; }
    public void setBidId(int bidId) { this.bidId = bidId; }

    public int getTenderId() { return tenderId; }
    public void setTenderId(int tenderId) { this.tenderId = tenderId; }

    public String getTenderTitle() { return tenderTitle; }
    public void setTenderTitle(String tenderTitle) { this.tenderTitle = tenderTitle; }

    public String getTenderReference() { return tenderReference; }
    public void setTenderReference(String tenderReference) { this.tenderReference = tenderReference; }

    public String getTenderStatus() { return tenderStatus; }
    public void setTenderStatus(String tenderStatus) { this.tenderStatus = tenderStatus; }

    public int getSupplierId() { return supplierId; }
    public void setSupplierId(int supplierId) { this.supplierId = supplierId; }

    public String getSupplierName() { return supplierName; }
    public void setSupplierName(String supplierName) { this.supplierName = supplierName; }

    public BigDecimal getBidAmount() { return bidAmount; }
    public void setBidAmount(BigDecimal bidAmount) { this.bidAmount = bidAmount; }

    public String getTechnicalStatement() { return technicalStatement; }
    public void setTechnicalStatement(String technicalStatement) { this.technicalStatement = technicalStatement; }

    public int getDeliveryDays() { return deliveryDays; }
    public void setDeliveryDays(int deliveryDays) { this.deliveryDays = deliveryDays; }

    public String getDocumentFilePath() { return documentFilePath; }
    public void setDocumentFilePath(String documentFilePath) { this.documentFilePath = documentFilePath; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public LocalDateTime getSubmittedAt() { return submittedAt; }
    public void setSubmittedAt(LocalDateTime submittedAt) { this.submittedAt = submittedAt; }

    public double getFinalScore() { return finalScore; }
    public void setFinalScore(double finalScore) { this.finalScore = finalScore; }

    @Override
    public String toString() {
        return "BidBean{" +
                "bidId=" + bidId +
                ", tenderId=" + tenderId +
                ", supplierId=" + supplierId +
                ", status='" + status + '\'' +
                '}';
    }
}