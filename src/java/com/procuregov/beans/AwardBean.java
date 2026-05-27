package com.procuregov.beans;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * AwardBean — JavaBean representing a contract award.
 * Encapsulates award notice data displayed to all suppliers who bid on the tender.
 *
 * @author Mosito Qhasho (2333952)
 */
public class AwardBean implements Serializable {

    private static final long serialVersionUID = 1L;

    private int awardId;
    private int tenderId;
    private String tenderReference;
    private String tenderTitle;
    private int winningBidId;
    private int supplierId;
    private String supplierName;
    private int awardedBy;
    private String awardedByName;
    private BigDecimal awardedValue;
    private String justification;
    private LocalDateTime awardDate;

    /** Default no-arg constructor required by JavaBean spec. */
    public AwardBean() {}

    public int getAwardId() { return awardId; }
    public void setAwardId(int awardId) { this.awardId = awardId; }

    public int getTenderId() { return tenderId; }
    public void setTenderId(int tenderId) { this.tenderId = tenderId; }

    public String getTenderReference() { return tenderReference; }
    public void setTenderReference(String tenderReference) { this.tenderReference = tenderReference; }

    public String getTenderTitle() { return tenderTitle; }
    public void setTenderTitle(String tenderTitle) { this.tenderTitle = tenderTitle; }

    public int getWinningBidId() { return winningBidId; }
    public void setWinningBidId(int winningBidId) { this.winningBidId = winningBidId; }

    public int getSupplierId() { return supplierId; }
    public void setSupplierId(int supplierId) { this.supplierId = supplierId; }

    public String getSupplierName() { return supplierName; }
    public void setSupplierName(String supplierName) { this.supplierName = supplierName; }

    public int getAwardedBy() { return awardedBy; }
    public void setAwardedBy(int awardedBy) { this.awardedBy = awardedBy; }

    public String getAwardedByName() { return awardedByName; }
    public void setAwardedByName(String awardedByName) { this.awardedByName = awardedByName; }

    public BigDecimal getAwardedValue() { return awardedValue; }
    public void setAwardedValue(BigDecimal awardedValue) { this.awardedValue = awardedValue; }

    public String getJustification() { return justification; }
    public void setJustification(String justification) { this.justification = justification; }

    public LocalDateTime getAwardDate() { return awardDate; }
    public void setAwardDate(LocalDateTime awardDate) { this.awardDate = awardDate; }
}
