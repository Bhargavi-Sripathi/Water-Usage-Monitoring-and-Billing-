package com.wm.wm.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public class BulkWaterPurchaseRequest {

    private Long communityId;

    private Long billingCycleId;

    private String purchaseType;

    private LocalDate purchaseDate;

    private BigDecimal volumeLiters;

    private BigDecimal unitCost;

    private String supplierName;

    private String referenceNumber;

    private String notes;


    public Long getCommunityId() {
        return communityId;
    }

    public void setCommunityId(Long communityId) {
        this.communityId = communityId;
    }


    public Long getBillingCycleId() {
        return billingCycleId;
    }

    public void setBillingCycleId(Long billingCycleId) {
        this.billingCycleId = billingCycleId;
    }


    public String getPurchaseType() {
        return purchaseType;
    }

    public void setPurchaseType(String purchaseType) {
        this.purchaseType = purchaseType;
    }


    public LocalDate getPurchaseDate() {
        return purchaseDate;
    }

    public void setPurchaseDate(LocalDate purchaseDate) {
        this.purchaseDate = purchaseDate;
    }


    public BigDecimal getVolumeLiters() {
        return volumeLiters;
    }

    public void setVolumeLiters(BigDecimal volumeLiters) {
        this.volumeLiters = volumeLiters;
    }


    public BigDecimal getUnitCost() {
        return unitCost;
    }

    public void setUnitCost(BigDecimal unitCost) {
        this.unitCost = unitCost;
    }


    public String getSupplierName() {
        return supplierName;
    }

    public void setSupplierName(String supplierName) {
        this.supplierName = supplierName;
    }


    public String getReferenceNumber() {
        return referenceNumber;
    }

    public void setReferenceNumber(String referenceNumber) {
        this.referenceNumber = referenceNumber;
    }


    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}