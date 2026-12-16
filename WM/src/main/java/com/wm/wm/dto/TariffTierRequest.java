package com.wm.wm.dto;

import java.math.BigDecimal;

public class TariffTierRequest {

    private Integer tierNumber;
    private BigDecimal fromKl;
    private BigDecimal toKl;
    private BigDecimal ratePerKl;

    public Integer getTierNumber() {
        return tierNumber;
    }

    public void setTierNumber(Integer tierNumber) {
        this.tierNumber = tierNumber;
    }

    public BigDecimal getFromKl() {
        return fromKl;
    }

    public void setFromKl(BigDecimal fromKl) {
        this.fromKl = fromKl;
    }

    public BigDecimal getToKl() {
        return toKl;
    }

    public void setToKl(BigDecimal toKl) {
        this.toKl = toKl;
    }

    public BigDecimal getRatePerKl() {
        return ratePerKl;
    }

    public void setRatePerKl(BigDecimal ratePerKl) {
        this.ratePerKl = ratePerKl;
    }
}