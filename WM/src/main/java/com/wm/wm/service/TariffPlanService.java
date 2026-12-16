package com.wm.wm.service;

import com.wm.wm.dto.TariffPlanRequest;
import com.wm.wm.dto.TariffTierRequest;
import com.wm.wm.entity.Community;
import com.wm.wm.entity.TariffPlan;
import com.wm.wm.entity.TariffTier;
import com.wm.wm.entity.User;
import com.wm.wm.repository.CommunityRepository;
import com.wm.wm.repository.TariffPlanRepository;
import com.wm.wm.repository.TariffTierRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class TariffPlanService {

    private final TariffPlanRepository tariffPlanRepository;
    private final TariffTierRepository tariffTierRepository;
    private final CommunityRepository communityRepository;
    private final AuthenticationService authenticationService;

    public TariffPlanService(
            TariffPlanRepository tariffPlanRepository,
            TariffTierRepository tariffTierRepository,
            CommunityRepository communityRepository,
            AuthenticationService authenticationService
    ) {
        this.tariffPlanRepository = tariffPlanRepository;
        this.tariffTierRepository = tariffTierRepository;
        this.communityRepository = communityRepository;
        this.authenticationService = authenticationService;
    }


    // =====================================================
    // CREATE TARIFF PLAN
    // =====================================================

    @Transactional
    public TariffPlan createPlan(
            TariffPlanRequest request
    ) {

        validateRequest(request);

        User currentUser =
                getAuthorizedAdmin();

        validateCommunityAccess(
                currentUser,
                request.getCommunityId()
        );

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

        boolean exists =
                tariffPlanRepository
                        .existsByCommunityIdAndPlanName(
                                request.getCommunityId(),
                                request.getPlanName()
                        );

        if (exists) {
            throw new RuntimeException(
                    "Tariff plan already exists for this community"
            );
        }

        TariffPlan plan =
                new TariffPlan();

        plan.setCommunity(
                community
        );

        plan.setPlanName(
                request.getPlanName()
        );

        plan.setDescription(
                request.getDescription()
        );

        if (request.getActive() == null) {
            plan.setActive(true);
        } else {
            plan.setActive(
                    request.getActive()
            );
        }

        TariffPlan savedPlan =
                tariffPlanRepository.save(
                        plan
                );

        saveTiers(
                savedPlan,
                request.getTiers()
        );

        return tariffPlanRepository
                .findById(
                        savedPlan.getId()
                )
                .orElseThrow(() ->
                        new RuntimeException(
                                "Tariff plan could not be loaded"
                        )
                );
    }


    // =====================================================
    // GET ALL PLANS FOR COMMUNITY
    // =====================================================

    public List<TariffPlan> getPlans(
            Long communityId
    ) {

        User currentUser =
                getAuthorizedAdmin();

        validateCommunityAccess(
                currentUser,
                communityId
        );

        return tariffPlanRepository
                .findByCommunityIdOrderByCreatedAtDesc(
                        communityId
                );
    }


    // =====================================================
    // GET SINGLE PLAN
    // =====================================================

    public TariffPlan getPlan(
            Long communityId,
            Long planId
    ) {

        User currentUser =
                getAuthorizedAdmin();

        validateCommunityAccess(
                currentUser,
                communityId
        );

        if (planId == null) {
            throw new RuntimeException(
                    "Tariff plan ID is required"
            );
        }

        return tariffPlanRepository
                .findByIdAndCommunityId(
                        planId,
                        communityId
                )
                .orElseThrow(() ->
                        new RuntimeException(
                                "Tariff plan not found"
                        )
                );
    }


    // =====================================================
    // UPDATE TARIFF PLAN
    // =====================================================

    @Transactional
    public TariffPlan updatePlan(
            Long communityId,
            Long planId,
            TariffPlanRequest request
    ) {

        User currentUser =
                getAuthorizedAdmin();

        validateCommunityAccess(
                currentUser,
                communityId
        );

        if (planId == null) {
            throw new RuntimeException(
                    "Tariff plan ID is required"
            );
        }

        if (request == null) {
            throw new RuntimeException(
                    "Request cannot be empty"
            );
        }

        if (request.getPlanName() == null ||
                request.getPlanName().isBlank()) {

            throw new RuntimeException(
                    "Plan name is required"
            );
        }

        TariffPlan plan =
                tariffPlanRepository
                        .findByIdAndCommunityId(
                                planId,
                                communityId
                        )
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Tariff plan not found"
                                )
                        );

        boolean duplicate =
                tariffPlanRepository
                        .existsByCommunityIdAndPlanName(
                                communityId,
                                request.getPlanName()
                        );

        if (duplicate &&
                !plan.getPlanName()
                        .equalsIgnoreCase(
                                request.getPlanName()
                        )) {

            throw new RuntimeException(
                    "Another tariff plan with this name already exists"
            );
        }

        // -----------------------------------------------------
        // UPDATE PLAN DETAILS
        // -----------------------------------------------------

        plan.setPlanName(
                request.getPlanName()
        );

        plan.setDescription(
                request.getDescription()
        );

        if (request.getActive() != null) {
            plan.setActive(
                    request.getActive()
            );
        }

        tariffPlanRepository.saveAndFlush(
                plan
        );


        // -----------------------------------------------------
        // REPLACE OLD TIERS
        // -----------------------------------------------------

        tariffTierRepository
                .deleteByTariffPlanId(
                        planId
                );

        tariffTierRepository.flush();


        // -----------------------------------------------------
        // SAVE UPDATED TIERS
        // -----------------------------------------------------

        if (request.getTiers() == null ||
                request.getTiers().isEmpty()) {

            throw new RuntimeException(
                    "At least one tariff tier is required"
            );
        }

        saveTiers(
                plan,
                request.getTiers()
        );


        // -----------------------------------------------------
        // RETURN UPDATED PLAN
        // -----------------------------------------------------

        return tariffPlanRepository
                .findByIdAndCommunityId(
                        planId,
                        communityId
                )
                .orElseThrow(() ->
                        new RuntimeException(
                                "Tariff plan could not be loaded"
                        )
                );
    }


    // =====================================================
    // ACTIVATE PLAN
    // =====================================================

    @Transactional
    public TariffPlan activatePlan(
            Long communityId,
            Long planId
    ) {

        TariffPlan plan =
                getPlan(
                        communityId,
                        planId
                );

        plan.setActive(true);

        return tariffPlanRepository.save(
                plan
        );
    }


    // =====================================================
    // DEACTIVATE PLAN
    // =====================================================

    @Transactional
    public TariffPlan deactivatePlan(
            Long communityId,
            Long planId
    ) {

        TariffPlan plan =
                getPlan(
                        communityId,
                        planId
                );

        plan.setActive(false);

        return tariffPlanRepository.save(
                plan
        );
    }


    // =====================================================
    // DELETE TARIFF PLAN
    // =====================================================

    @Transactional
    public void deletePlan(
            Long communityId,
            Long planId
    ) {

        User currentUser =
                getAuthorizedAdmin();

        validateCommunityAccess(
                currentUser,
                communityId
        );

        if (planId == null) {
            throw new RuntimeException(
                    "Tariff plan ID is required"
            );
        }

        TariffPlan plan =
                tariffPlanRepository
                        .findByIdAndCommunityId(
                                planId,
                                communityId
                        )
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Tariff plan not found"
                                )
                        );

        // -----------------------------------------------------
        // DELETE ALL TIERS FIRST
        // -----------------------------------------------------

        tariffTierRepository
                .deleteByTariffPlanId(
                        planId
                );

        tariffTierRepository.flush();

        // -----------------------------------------------------
        // DELETE PLAN
        // -----------------------------------------------------

        tariffPlanRepository.delete(
                plan
        );

        tariffPlanRepository.flush();
    }


    // =====================================================
    // SAVE TARIFF TIERS
    // =====================================================

    private void saveTiers(
            TariffPlan plan,
            List<TariffTierRequest> tierRequests
    ) {

        if (tierRequests == null ||
                tierRequests.isEmpty()) {

            throw new RuntimeException(
                    "At least one tariff tier is required"
            );
        }

        for (TariffTierRequest request :
                tierRequests) {

            validateTier(request);

            TariffTier tier =
                    new TariffTier();

            tier.setTariffPlan(
                    plan
            );

            tier.setTierNumber(
                    request.getTierNumber()
            );

            tier.setFromKl(
                    request.getFromKl()
            );

            tier.setToKl(
                    request.getToKl()
            );

            tier.setRatePerKl(
                    request.getRatePerKl()
            );

            tariffTierRepository.save(
                    tier
            );
        }
    }


    // =====================================================
    // VALIDATE PLAN REQUEST
    // =====================================================

    private void validateRequest(
            TariffPlanRequest request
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

        if (request.getPlanName() == null ||
                request.getPlanName().isBlank()) {

            throw new RuntimeException(
                    "Plan name is required"
            );
        }

        if (request.getTiers() == null ||
                request.getTiers().isEmpty()) {

            throw new RuntimeException(
                    "At least one tariff tier is required"
            );
        }
    }


    // =====================================================
    // VALIDATE TIER
    // =====================================================

    private void validateTier(
            TariffTierRequest request
    ) {

        if (request == null) {
            throw new RuntimeException(
                    "Tariff tier cannot be empty"
            );
        }

        if (request.getTierNumber() == null ||
                request.getTierNumber() <= 0) {

            throw new RuntimeException(
                    "Tier number must be greater than 0"
            );
        }

        if (request.getFromKl() == null ||
                request.getFromKl()
                        .compareTo(BigDecimal.ZERO) < 0) {

            throw new RuntimeException(
                    "From kL must be zero or greater"
            );
        }

        if (request.getToKl() != null &&
                request.getToKl()
                        .compareTo(
                                request.getFromKl()
                        ) <= 0) {

            throw new RuntimeException(
                    "To kL must be greater than From kL"
            );
        }

        if (request.getRatePerKl() == null ||
                request.getRatePerKl()
                        .compareTo(BigDecimal.ZERO) < 0) {

            throw new RuntimeException(
                    "Rate per kL cannot be negative"
            );
        }
    }


    // =====================================================
    // AUTHORIZATION
    // =====================================================

    private User getAuthorizedAdmin() {

        User currentUser =
                authenticationService
                        .getCurrentUser();

        if (!"ADMIN".equalsIgnoreCase(
                currentUser.getRole()
        )) {

            throw new RuntimeException(
                    "Only community admins can access tariff plans"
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


    // =====================================================
    // COMMUNITY ACCESS
    // =====================================================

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
                    "You cannot access another community's tariff plans"
            );
        }
    }
}