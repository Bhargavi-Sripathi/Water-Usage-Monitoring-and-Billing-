package com.wm.wm.service;

import com.wm.wm.entity.Community;
import com.wm.wm.repository.CommunityRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class AlertScheduler {

    private final AlertEngineService alertEngineService;
    private final CommunityRepository communityRepository;

    public AlertScheduler(
            AlertEngineService alertEngineService,
            CommunityRepository communityRepository) {

        this.alertEngineService = alertEngineService;
        this.communityRepository = communityRepository;
    }

    @Scheduled(fixedRate = 3600000)
    public void runScheduledAlertChecks() {

        List<Community> communities =
                communityRepository.findAll();

        for (Community community : communities) {

            try {

                alertEngineService.runAlertChecks(
                        community.getId()
                );

            } catch (Exception e) {

                System.err.println(
                        "Alert check failed for community "
                                + community.getId()
                                + ": "
                                + e.getMessage()
                );
            }
        }
    }
}