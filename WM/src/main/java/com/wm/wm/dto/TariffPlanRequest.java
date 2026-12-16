package com.wm.wm.dto;

import java.util.List;

public class TariffPlanRequest {

    private Long communityId;
    private String planName;
    private String description;
    private Boolean active;
    private List<TariffTierRequest> tiers;

    public Long getCommunityId() {
        return communityId;
    }

    public void setCommunityId(Long communityId) {
        this.communityId = communityId;
    }

    public String getPlanName() {
        return planName;
    }

    public void setPlanName(String planName) {
        this.planName = planName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Boolean getActive() {
        return active;
    }

    public void setActive(Boolean active) {
        this.active = active;
    }

    public List<TariffTierRequest> getTiers() {
        return tiers;
    }

    public void setTiers(List<TariffTierRequest> tiers) {
        this.tiers = tiers;
    }
}