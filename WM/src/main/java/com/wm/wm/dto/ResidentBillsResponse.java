package com.wm.wm.dto;

import java.math.BigDecimal;
import java.util.List;

public class ResidentBillsResponse {

    private BigDecimal outstandingBalance;
    private int pendingBills;
    private String flatNumber;
    private String meterNumber;
    private List<ResidentBillResponse> bills;

    public BigDecimal getOutstandingBalance() {
        return outstandingBalance;
    }

    public void setOutstandingBalance(
            BigDecimal outstandingBalance) {
        this.outstandingBalance = outstandingBalance;
    }

    public int getPendingBills() {
        return pendingBills;
    }

    public void setPendingBills(int pendingBills) {
        this.pendingBills = pendingBills;
    }

    public String getFlatNumber() {
        return flatNumber;
    }

    public void setFlatNumber(String flatNumber) {
        this.flatNumber = flatNumber;
    }

    public String getMeterNumber() {
        return meterNumber;
    }

    public void setMeterNumber(String meterNumber) {
        this.meterNumber = meterNumber;
    }

    public List<ResidentBillResponse> getBills() {
        return bills;
    }

    public void setBills(List<ResidentBillResponse> bills) {
        this.bills = bills;
    }
}