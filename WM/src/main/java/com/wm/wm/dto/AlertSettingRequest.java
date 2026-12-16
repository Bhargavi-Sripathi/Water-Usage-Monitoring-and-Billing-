package com.wm.wm.dto;

import java.math.BigDecimal;

public class AlertSettingRequest {

    private Long communityId;
    private BigDecimal usageThresholdKl;
    private Boolean leakageDetectionEnabled;
    private Boolean thresholdAlertEnabled;
    private Boolean emailAlertEnabled;

    public Long getCommunityId() {
        return communityId;
    }

    public void setCommunityId(Long communityId) {
        this.communityId = communityId;
    }

    public BigDecimal getUsageThresholdKl() {
        return usageThresholdKl;
    }

    public void setUsageThresholdKl(BigDecimal usageThresholdKl) {
        this.usageThresholdKl = usageThresholdKl;
    }

    public Boolean getLeakageDetectionEnabled() {
        return leakageDetectionEnabled;
    }

    public void setLeakageDetectionEnabled(Boolean leakageDetectionEnabled) {
        this.leakageDetectionEnabled = leakageDetectionEnabled;
    }

    public Boolean getThresholdAlertEnabled() {
        return thresholdAlertEnabled;
    }

    public void setThresholdAlertEnabled(Boolean thresholdAlertEnabled) {
        this.thresholdAlertEnabled = thresholdAlertEnabled;
    }

    public Boolean getEmailAlertEnabled() {
        return emailAlertEnabled;
    }

    public void setEmailAlertEnabled(Boolean emailAlertEnabled) {
        this.emailAlertEnabled = emailAlertEnabled;
    }
}