package com.procuregov.beans;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * TenderBean — Encapsulates tender data for DAO → Servlet → JSP flow
 */
public class TenderBean implements Serializable {

    private static final long serialVersionUID = 1L;

    private int tenderId;
    private int createdBy;
    private String createdByName;

    private String referenceNumber;
    private String title;
    private String category;
    private String description;

    private BigDecimal estimatedValue;
    private LocalDateTime closingDatetime;

    private String noticeFilePath;
    private String status;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // ================= FORMATTER =================
    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    // ================= CLEAN JSP DISPLAY =================
    public String getClosingDatetimeFormatted() {
        return closingDatetime == null ? "" :
                closingDatetime.format(FORMATTER);
    }

    // ================= BUSINESS LOGIC =================

    public boolean isAcceptingBids() {
        return "Open".equalsIgnoreCase(status) &&
                closingDatetime != null &&
                LocalDateTime.now().isBefore(closingDatetime);
    }

    public boolean isClosed() {
        return closingDatetime != null &&
                closingDatetime.isBefore(LocalDateTime.now());
    }

    public boolean isClosingSoon() {
        return closingDatetime != null &&
                LocalDateTime.now().plusDays(3).isAfter(closingDatetime)
                && !isClosed();
    }

    // ================= GETTERS & SETTERS =================

    public int getTenderId() { return tenderId; }
    public void setTenderId(int tenderId) { this.tenderId = tenderId; }

    public int getCreatedBy() { return createdBy; }
    public void setCreatedBy(int createdBy) { this.createdBy = createdBy; }

    public String getCreatedByName() { return createdByName; }
    public void setCreatedByName(String createdByName) { this.createdByName = createdByName; }

    public String getReferenceNumber() { return referenceNumber; }
    public void setReferenceNumber(String referenceNumber) { this.referenceNumber = referenceNumber; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public BigDecimal getEstimatedValue() { return estimatedValue; }
    public void setEstimatedValue(BigDecimal estimatedValue) { this.estimatedValue = estimatedValue; }

    public LocalDateTime getClosingDatetime() { return closingDatetime; }
    public void setClosingDatetime(LocalDateTime closingDatetime) { this.closingDatetime = closingDatetime; }

    public String getNoticeFilePath() { return noticeFilePath; }
    public void setNoticeFilePath(String noticeFilePath) { this.noticeFilePath = noticeFilePath; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    // ================= DEBUG =================
    @Override
    public String toString() {
        return "TenderBean{" +
                "tenderId=" + tenderId +
                ", referenceNumber='" + referenceNumber + '\'' +
                ", status='" + status + '\'' +
                '}';
    }
}