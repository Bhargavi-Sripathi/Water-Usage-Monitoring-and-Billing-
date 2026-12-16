package com.wm.wm.service;

import com.wm.wm.dto.BillingCycleRequest;
import com.wm.wm.entity.BillingCycle;
import com.wm.wm.entity.Community;
import com.wm.wm.entity.User;
import com.wm.wm.repository.BillingCycleRepository;
import com.wm.wm.repository.CommunityRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class BillingCycleService {

    private final BillingCycleRepository billingCycleRepository;
    private final CommunityRepository communityRepository;
    private final AuthenticationService authenticationService;

    public BillingCycleService(
            BillingCycleRepository billingCycleRepository,
            CommunityRepository communityRepository,
            AuthenticationService authenticationService
    ) {
        this.billingCycleRepository = billingCycleRepository;
        this.communityRepository = communityRepository;
        this.authenticationService = authenticationService;
    }

    // Create billing cycle
    public BillingCycle createCycle(
            BillingCycleRequest request
    ) {

        if (request == null) {
            throw new RuntimeException(
                    "Request cannot be empty"
            );
        }

        if (request.getCommunityId() == null) {
            throw new RuntimeException(
                    "Community ID is required"
            );
        }

        User currentUser =
                getAuthorizedAdmin();

        validateCommunityAccess(
                currentUser,
                request.getCommunityId()
        );

        if (request.getCycleName() == null ||
                request.getCycleName().isBlank()) {

            throw new RuntimeException(
                    "Cycle name is required"
            );
        }

        if (request.getStartDate() == null ||
                request.getEndDate() == null) {

            throw new RuntimeException(
                    "Start date and end date are required"
            );
        }

        if (request.getStartDate().isAfter(
                request.getEndDate()
        )) {

            throw new RuntimeException(
                    "Start date cannot be after end date"
            );
        }

        boolean exists =
                billingCycleRepository
                        .existsByCommunityIdAndCycleName(
                                request.getCommunityId(),
                                request.getCycleName()
                        );

        if (exists) {
            throw new RuntimeException(
                    "Billing cycle already exists for this community"
            );
        }

        Community community =
                communityRepository
                        .findById(
                                request.getCommunityId()
                        )
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Community not found"
                                )
                        );

        BillingCycle cycle =
                new BillingCycle();

        cycle.setCommunity(community);
        cycle.setCycleName(
                request.getCycleName()
        );
        cycle.setStartDate(
                request.getStartDate()
        );
        cycle.setEndDate(
                request.getEndDate()
        );
        cycle.setDueDate(
                request.getDueDate()
        );
        cycle.setStatus("OPEN");

        return billingCycleRepository.save(
                cycle
        );
    }


    // Get all cycles for one community
    public List<BillingCycle> getCycles(
            Long communityId
    ) {

        User currentUser =
                getAuthorizedAdmin();

        validateCommunityAccess(
                currentUser,
                communityId
        );

        return billingCycleRepository
                .findByCommunityIdOrderByStartDateDesc(
                        communityId
                );
    }


    // Get one cycle
    public BillingCycle getCycle(
            Long communityId,
            Long cycleId
    ) {

        User currentUser =
                getAuthorizedAdmin();

        validateCommunityAccess(
                currentUser,
                communityId
        );

        if (cycleId == null) {
            throw new RuntimeException(
                    "Billing cycle ID is required"
            );
        }

        return billingCycleRepository
                .findByIdAndCommunityId(
                        cycleId,
                        communityId
                )
                .orElseThrow(() ->
                        new RuntimeException(
                                "Billing cycle not found"
                        )
                );
    }


    // Finalize cycle
    public BillingCycle finalizeCycle(
            Long communityId,
            Long cycleId
    ) {

        BillingCycle cycle =
                getCycle(
                        communityId,
                        cycleId
                );

        if ("ARCHIVED".equalsIgnoreCase(
                cycle.getStatus()
        )) {

            throw new RuntimeException(
                    "Archived cycle cannot be finalized"
            );
        }

        cycle.setStatus(
                "FINALIZED"
        );

        cycle.setFinalizedAt(
                LocalDateTime.now()
        );

        return billingCycleRepository.save(
                cycle
        );
    }


    // Archive cycle
    public BillingCycle archiveCycle(
            Long communityId,
            Long cycleId
    ) {

        BillingCycle cycle =
                getCycle(
                        communityId,
                        cycleId
                );

        if (!"FINALIZED".equalsIgnoreCase(
                cycle.getStatus()
        )) {

            throw new RuntimeException(
                    "Only finalized cycles can be archived"
            );
        }

        cycle.setStatus(
                "ARCHIVED"
        );

        return billingCycleRepository.save(
                cycle
        );
    }


    // Get authenticated community admin
    private User getAuthorizedAdmin() {

        User currentUser =
                authenticationService.getCurrentUser();

        if (!"ADMIN".equalsIgnoreCase(
                currentUser.getRole()
        )) {

            throw new RuntimeException(
                    "Only community admins can access billing cycles"
            );
        }

        if (currentUser.getCommunity() == null ||
                currentUser.getCommunity().getId() == null) {

            throw new RuntimeException(
                    "Community information not found"
            );
        }

        return currentUser;
    }


    // Validate requested community against logged-in user's community
    private void validateCommunityAccess(
            User currentUser,
            Long requestedCommunityId
    ) {

        if (requestedCommunityId == null) {
            throw new RuntimeException(
                    "Community ID is required"
            );
        }

        Long currentCommunityId =
                currentUser.getCommunity().getId();

        if (!currentCommunityId.equals(
                requestedCommunityId
        )) {

            throw new RuntimeException(
                    "You cannot access another community's billing cycles"
            );
        }
    }
}