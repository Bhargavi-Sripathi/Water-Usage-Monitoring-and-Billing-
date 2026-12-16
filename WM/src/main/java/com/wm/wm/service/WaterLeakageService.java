package com.wm.wm.service;

import com.wm.wm.entity.User;
import com.wm.wm.entity.WaterLeakage;
import com.wm.wm.repository.WaterLeakageRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class WaterLeakageService {

    private final WaterLeakageRepository waterLeakageRepository;
    private final AuthenticationService authenticationService;

    public WaterLeakageService(
            WaterLeakageRepository waterLeakageRepository,
            AuthenticationService authenticationService
    ) {
        this.waterLeakageRepository = waterLeakageRepository;
        this.authenticationService = authenticationService;
    }

    // =========================================================
    // CREATE WATER LEAKAGE
    // =========================================================

    public WaterLeakage createLeakage(
            WaterLeakage leakage
    ) {

        User currentUser =
                authenticationService.getCurrentUser();

        if (!currentUser.getRole()
                .equalsIgnoreCase("COMMUNITY_ADMIN") &&
                !currentUser.getRole()
                        .equalsIgnoreCase("ADMIN")) {

            throw new RuntimeException(
                    "Only Community Admin can manage water leakages"
            );
        }

        if (currentUser.getCommunity() == null) {

            throw new RuntimeException(
                    "Community Admin is not assigned to a community"
            );
        }

        if (leakage.getLocation() == null ||
                leakage.getLocation().trim().isEmpty()) {

            throw new RuntimeException(
                    "Leakage location is required"
            );
        }

        if (leakage.getLeakageType() == null ||
                leakage.getLeakageType().trim().isEmpty()) {

            throw new RuntimeException(
                    "Leakage type is required"
            );
        }

        leakage.setCommunityId(
                currentUser.getCommunity().getId()
        );

        leakage.setLocation(
                leakage.getLocation().trim()
        );

        leakage.setLeakageType(
                leakage.getLeakageType().trim()
        );

        if (leakage.getPriority() == null) {
            leakage.setPriority(
                    WaterLeakage.Priority.MEDIUM
            );
        }

        leakage.setStatus(
                WaterLeakage.Status.OPEN
        );

        LocalDateTime now =
                LocalDateTime.now();

        leakage.setReportedDate(now);
        leakage.setCreatedAt(now);
        leakage.setUpdatedAt(now);

        leakage.setResolvedDate(null);

        return waterLeakageRepository.save(leakage);
    }


    // =========================================================
    // GET COMMUNITY LEAKAGES
    // =========================================================

    public List<WaterLeakage> getCommunityLeakages() {

        User currentUser =
                authenticationService.getCurrentUser();

        if (!currentUser.getRole()
                .equalsIgnoreCase("COMMUNITY_ADMIN") &&
                !currentUser.getRole()
                        .equalsIgnoreCase("ADMIN")) {

            throw new RuntimeException(
                    "Only Community Admin can access water leakages"
            );
        }

        if (currentUser.getCommunity() == null) {

            throw new RuntimeException(
                    "Community Admin is not assigned to a community"
            );
        }

        Long communityId =
                currentUser.getCommunity().getId();

        return waterLeakageRepository
                .findByCommunityId(communityId);
    }


    // =========================================================
    // GET SINGLE LEAKAGE
    // =========================================================

    public WaterLeakage getLeakageById(
            Long leakageId
    ) {

        User currentUser =
                authenticationService.getCurrentUser();

        if (!currentUser.getRole()
                .equalsIgnoreCase("COMMUNITY_ADMIN") &&
                !currentUser.getRole()
                        .equalsIgnoreCase("ADMIN")) {

            throw new RuntimeException(
                    "Only Community Admin can access water leakages"
            );
        }

        if (currentUser.getCommunity() == null) {

            throw new RuntimeException(
                    "Community Admin is not assigned to a community"
            );
        }

        WaterLeakage leakage =
                waterLeakageRepository.findById(leakageId)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Water leakage not found"
                                ));

        if (!leakage.getCommunityId()
                .equals(currentUser.getCommunity().getId())) {

            throw new RuntimeException(
                    "You are not authorized to access this leakage"
            );
        }

        return leakage;
    }


    // =========================================================
    // UPDATE WATER LEAKAGE
    // =========================================================

    public WaterLeakage updateLeakage(
            Long leakageId,
            WaterLeakage updatedLeakage
    ) {

        User currentUser =
                authenticationService.getCurrentUser();

        if (!currentUser.getRole()
                .equalsIgnoreCase("COMMUNITY_ADMIN") &&
                !currentUser.getRole()
                        .equalsIgnoreCase("ADMIN")) {

            throw new RuntimeException(
                    "Only Community Admin can update water leakages"
            );
        }

        if (currentUser.getCommunity() == null) {

            throw new RuntimeException(
                    "Community Admin is not assigned to a community"
            );
        }

        WaterLeakage leakage =
                waterLeakageRepository.findById(leakageId)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Water leakage not found"
                                ));

        if (!leakage.getCommunityId()
                .equals(currentUser.getCommunity().getId())) {

            throw new RuntimeException(
                    "You are not authorized to update this leakage"
            );
        }

        if (updatedLeakage.getLocation() != null &&
                !updatedLeakage.getLocation()
                        .trim().isEmpty()) {

            leakage.setLocation(
                    updatedLeakage.getLocation().trim()
            );
        }

        if (updatedLeakage.getLeakageType() != null &&
                !updatedLeakage.getLeakageType()
                        .trim().isEmpty()) {

            leakage.setLeakageType(
                    updatedLeakage.getLeakageType().trim()
            );
        }

        if (updatedLeakage.getDescription() != null) {

            leakage.setDescription(
                    updatedLeakage.getDescription().trim()
            );
        }

        if (updatedLeakage.getPriority() != null) {

            leakage.setPriority(
                    updatedLeakage.getPriority()
            );
        }

        if (updatedLeakage.getStatus() != null) {

            leakage.setStatus(
                    updatedLeakage.getStatus()
            );

            if (updatedLeakage.getStatus()
                    == WaterLeakage.Status.RESOLVED) {

                leakage.setResolvedDate(
                        LocalDateTime.now()
                );
            } else {

                leakage.setResolvedDate(null);
            }
        }

        if (updatedLeakage.getRemarks() != null) {

            leakage.setRemarks(
                    updatedLeakage.getRemarks().trim()
            );
        }

        leakage.setUpdatedAt(
                LocalDateTime.now()
        );

        return waterLeakageRepository.save(leakage);
    }


    // =========================================================
    // DELETE WATER LEAKAGE
    // =========================================================

    public void deleteLeakage(
            Long leakageId
    ) {

        User currentUser =
                authenticationService.getCurrentUser();

        if (!currentUser.getRole()
                .equalsIgnoreCase("COMMUNITY_ADMIN") &&
                !currentUser.getRole()
                        .equalsIgnoreCase("ADMIN")) {

            throw new RuntimeException(
                    "Only Community Admin can delete water leakages"
            );
        }

        WaterLeakage leakage =
                getLeakageById(leakageId);

        waterLeakageRepository.delete(leakage);
    }
}