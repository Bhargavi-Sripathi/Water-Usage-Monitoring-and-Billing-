package com.wm.wm.service;

import com.wm.wm.dto.AlertSettingRequest;
import com.wm.wm.entity.AlertSetting;
import com.wm.wm.entity.Community;
import com.wm.wm.repository.AlertSettingRepository;
import com.wm.wm.repository.CommunityRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
public class AlertSettingService {

    private final AlertSettingRepository alertSettingRepository;
    private final CommunityRepository communityRepository;

    public AlertSettingService(
            AlertSettingRepository alertSettingRepository,
            CommunityRepository communityRepository) {
        this.alertSettingRepository = alertSettingRepository;
        this.communityRepository = communityRepository;
    }

    public AlertSetting getSettings(Long communityId) {

        if (communityId == null) {
            throw new RuntimeException("Community ID is required");
        }

        return alertSettingRepository.findByCommunityId(communityId)
                .orElseGet(() -> createDefaultSettings(communityId));
    }

    public AlertSetting saveSettings(AlertSettingRequest request) {

        if (request == null || request.getCommunityId() == null) {
            throw new RuntimeException("Community ID is required");
        }

        if (request.getUsageThresholdKl() == null ||
                request.getUsageThresholdKl().compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException(
                    "Usage threshold must be greater than zero"
            );
        }

        Community community = communityRepository
                .findById(request.getCommunityId())
                .orElseThrow(() ->
                        new RuntimeException("Community not found")
                );

        AlertSetting setting = alertSettingRepository
                .findByCommunityId(request.getCommunityId())
                .orElseGet(AlertSetting::new);

        setting.setCommunity(community);
        setting.setUsageThresholdKl(request.getUsageThresholdKl());

        setting.setLeakageDetectionEnabled(
                request.getLeakageDetectionEnabled() != null
                        ? request.getLeakageDetectionEnabled()
                        : true
        );

        setting.setThresholdAlertEnabled(
                request.getThresholdAlertEnabled() != null
                        ? request.getThresholdAlertEnabled()
                        : true
        );

        setting.setEmailAlertEnabled(
                request.getEmailAlertEnabled() != null
                        ? request.getEmailAlertEnabled()
                        : true
        );

        return alertSettingRepository.save(setting);
    }

    private AlertSetting createDefaultSettings(Long communityId) {

        Community community = communityRepository
                .findById(communityId)
                .orElseThrow(() ->
                        new RuntimeException("Community not found")
                );

        AlertSetting setting = new AlertSetting();

        setting.setCommunity(community);
        setting.setUsageThresholdKl(
                new BigDecimal("100.00")
        );
        setting.setLeakageDetectionEnabled(true);
        setting.setThresholdAlertEnabled(true);
        setting.setEmailAlertEnabled(true);

        return alertSettingRepository.save(setting);
    }
}