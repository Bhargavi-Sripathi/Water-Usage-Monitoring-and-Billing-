package com.wm.wm.service;

import com.wm.wm.dto.CostDistributionRequest;
import com.wm.wm.entity.BillingCycle;
import com.wm.wm.entity.BulkWaterPurchase;
import com.wm.wm.entity.CostDistribution;
import com.wm.wm.entity.HouseholdBillingProfile;
import com.wm.wm.entity.MeterReading;
import com.wm.wm.entity.User;
import com.wm.wm.repository.BillingCycleRepository;
import com.wm.wm.repository.BulkWaterPurchaseRepository;
import com.wm.wm.repository.CostDistributionRepository;
import com.wm.wm.repository.HouseholdBillingProfileRepository;
import com.wm.wm.repository.MeterReadingRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

@Service
public class CostDistributionService {

    private final CostDistributionRepository costDistributionRepository;
    private final BillingCycleRepository billingCycleRepository;
    private final BulkWaterPurchaseRepository bulkWaterPurchaseRepository;
    private final HouseholdBillingProfileRepository householdBillingProfileRepository;
    private final MeterReadingRepository meterReadingRepository;
    private final AuthenticationService authenticationService;

    public CostDistributionService(
            CostDistributionRepository costDistributionRepository,
            BillingCycleRepository billingCycleRepository,
            BulkWaterPurchaseRepository bulkWaterPurchaseRepository,
            HouseholdBillingProfileRepository householdBillingProfileRepository,
            MeterReadingRepository meterReadingRepository,
            AuthenticationService authenticationService
    ) {
        this.costDistributionRepository =
                costDistributionRepository;

        this.billingCycleRepository =
                billingCycleRepository;

        this.bulkWaterPurchaseRepository =
                bulkWaterPurchaseRepository;

        this.householdBillingProfileRepository =
                householdBillingProfileRepository;

        this.meterReadingRepository =
                meterReadingRepository;

        this.authenticationService =
                authenticationService;
    }

    // =====================================================
    // GENERATE COST DISTRIBUTION
    // =====================================================

    @Transactional
    public List<CostDistribution> generateDistribution(
            CostDistributionRequest request
    ) {

        validateRequest(request);

        // -------------------------------------------------
        // AUTHORIZATION
        // -------------------------------------------------

        User currentUser =
                getAuthorizedAdmin();

        validateCommunityAccess(
                currentUser,
                request.getCommunityId()
        );

        Long communityId =
                request.getCommunityId();

        Long billingCycleId =
                request.getBillingCycleId();


        // -------------------------------------------------
        // 1. GET BILLING CYCLE
        // -------------------------------------------------

        BillingCycle billingCycle =
                billingCycleRepository
                        .findByIdAndCommunityId(
                                billingCycleId,
                                communityId
                        )
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Billing cycle not found for this community"
                                )
                        );


        // -------------------------------------------------
        // 2. CHECK BILLING CYCLE STATUS
        // -------------------------------------------------

        if ("ARCHIVED".equalsIgnoreCase(
                billingCycle.getStatus()
        )) {

            throw new RuntimeException(
                    "Cannot generate distribution for an archived cycle"
            );
        }


        // -------------------------------------------------
        // 3. GET BULK WATER PURCHASES
        // -------------------------------------------------

        List<BulkWaterPurchase> purchases =
                bulkWaterPurchaseRepository
                        .findByCommunityIdAndBillingCycleIdOrderByPurchaseDateDesc(
                                communityId,
                                billingCycleId
                        );


        if (purchases.isEmpty()) {

            throw new RuntimeException(
                    "No bulk water purchases found for this billing cycle"
            );
        }


        // -------------------------------------------------
        // 4. CALCULATE TOTAL WATER COST
        // -------------------------------------------------

        BigDecimal totalWaterCost =
                purchases.stream()
                        .map(
                                BulkWaterPurchase::getTotalCost
                        )
                        .filter(
                                cost -> cost != null
                        )
                        .reduce(
                                BigDecimal.ZERO,
                                BigDecimal::add
                        )
                        .setScale(
                                2,
                                RoundingMode.HALF_UP
                        );


        if (totalWaterCost.compareTo(
                BigDecimal.ZERO
        ) <= 0) {

            throw new RuntimeException(
                    "Total water purchase cost must be greater than zero"
            );
        }


        // -------------------------------------------------
        // 5. GET HOUSEHOLD BILLING PROFILES
        // -------------------------------------------------

        List<HouseholdBillingProfile> profiles =
                householdBillingProfileRepository
                        .findByUserCommunityId(
                                communityId
                        );


        if (profiles.isEmpty()) {

            throw new RuntimeException(
                    "No household billing profiles found for this community"
            );
        }


        // -------------------------------------------------
        // 6. CALCULATE TOTAL METERED CONSUMPTION
        // -------------------------------------------------

        BigDecimal totalMeteredConsumption =
                BigDecimal.ZERO;


        BigDecimal totalArea =
                BigDecimal.ZERO;


        for (HouseholdBillingProfile profile :
                profiles) {

            User user =
                    profile.getUser();


            if (Boolean.TRUE.equals(
                    profile.getHasMeter()
            )) {

                BigDecimal consumption =
                        getConsumptionForHousehold(
                                user,
                                billingCycle
                        );

                totalMeteredConsumption =
                        totalMeteredConsumption.add(
                                consumption
                        );

            } else {

                BigDecimal area =
                        profile.getAreaSqft();


                if (area == null ||
                        area.compareTo(
                                BigDecimal.ZERO
                        ) <= 0) {

                    throw new RuntimeException(
                            "Area is required for household without meter: "
                                    + user.getFullName()
                    );
                }


                totalArea =
                        totalArea.add(area);
            }
        }


        // -------------------------------------------------
        // 7. VALIDATE METERED CONSUMPTION
        // -------------------------------------------------

        if (totalMeteredConsumption.compareTo(
                BigDecimal.ZERO
        ) <= 0) {

            throw new RuntimeException(
                    "No meter consumption found for this billing cycle"
            );
        }


        // -------------------------------------------------
        // 8. VALIDATE AREA-BASED HOUSEHOLDS
        // -------------------------------------------------

        boolean hasAreaBasedHouseholds =
                profiles.stream()
                        .anyMatch(
                                profile ->
                                        !Boolean.TRUE.equals(
                                                profile.getHasMeter()
                                        )
                        );


        if (hasAreaBasedHouseholds &&
                totalArea.compareTo(
                        BigDecimal.ZERO
                ) <= 0) {

            throw new RuntimeException(
                    "Total area must be greater than zero for area-based distribution"
            );
        }


        // -------------------------------------------------
        // 9. REMOVE OLD DISTRIBUTION
        // -------------------------------------------------

        costDistributionRepository
                .deleteByBillingCycleId(
                        billingCycleId
                );


        // -------------------------------------------------
        // 10. CREATE NEW DISTRIBUTIONS
        // -------------------------------------------------

        List<CostDistribution> distributions =
                new ArrayList<>();


        BigDecimal totalAllocated =
                BigDecimal.ZERO;


        for (HouseholdBillingProfile profile :
                profiles) {

            User user =
                    profile.getUser();


            BigDecimal consumptionKl =
                    getConsumptionForHousehold(
                            user,
                            billingCycle
                    );


            BigDecimal areaSqft =
                    profile.getAreaSqft();


            BigDecimal allocatedCost;


            String distributionMethod;


            // =================================================
            // METERED HOUSEHOLD
            // =================================================

            if (Boolean.TRUE.equals(
                    profile.getHasMeter()
            )) {

                distributionMethod =
                        "METERED";


                allocatedCost =
                        totalWaterCost
                                .multiply(
                                        consumptionKl
                                )
                                .divide(
                                        totalMeteredConsumption,
                                        2,
                                        RoundingMode.HALF_UP
                                );

            }

            // =================================================
            // NON-METERED HOUSEHOLD
            // =================================================

            else {

                distributionMethod =
                        "AREA_BASED";


                if (areaSqft == null ||
                        areaSqft.compareTo(
                                BigDecimal.ZERO
                        ) <= 0) {

                    throw new RuntimeException(
                            "Valid area is required for household: "
                                    + user.getFullName()
                    );
                }


                allocatedCost =
                        totalWaterCost
                                .multiply(
                                        areaSqft
                                )
                                .divide(
                                        totalArea,
                                        2,
                                        RoundingMode.HALF_UP
                                );
            }


            allocatedCost =
                    allocatedCost.setScale(
                            2,
                            RoundingMode.HALF_UP
                    );


            // -------------------------------------------------
            // CREATE DISTRIBUTION RECORD
            // -------------------------------------------------

            CostDistribution distribution =
                    new CostDistribution();


            distribution.setBillingCycle(
                    billingCycle
            );


            distribution.setUser(
                    user
            );


            distribution.setConsumptionKl(
                    consumptionKl
            );


            distribution.setDistributionMethod(
                    distributionMethod
            );


            distribution.setAreaSqft(
                    areaSqft
            );


            distribution.setAllocatedCost(
                    allocatedCost
            );


            distributions.add(
                    distribution
            );


            totalAllocated =
                    totalAllocated.add(
                            allocatedCost
                    );
        }


        // -------------------------------------------------
        // 11. HANDLE ROUNDING DIFFERENCE
        // -------------------------------------------------

        BigDecimal difference =
                totalWaterCost.subtract(
                        totalAllocated
                );


        if (!distributions.isEmpty() &&
                difference.compareTo(
                        BigDecimal.ZERO
                ) != 0) {

            CostDistribution first =
                    distributions.get(0);


            first.setAllocatedCost(
                    first.getAllocatedCost()
                            .add(difference)
                            .setScale(
                                    2,
                                    RoundingMode.HALF_UP
                            )
            );
        }


        // -------------------------------------------------
        // 12. SAVE DISTRIBUTIONS
        // -------------------------------------------------

        return costDistributionRepository.saveAll(
                distributions
        );
    }


    // =====================================================
    // GET DISTRIBUTION
    // =====================================================

    public List<CostDistribution> getDistribution(
            Long communityId,
            Long billingCycleId
    ) {

        if (communityId == null) {

            throw new RuntimeException(
                    "Community ID is required"
            );
        }


        if (billingCycleId == null) {

            throw new RuntimeException(
                    "Billing cycle ID is required"
            );
        }


        // -------------------------------------------------
        // AUTHORIZATION
        // -------------------------------------------------

        User currentUser =
                getAuthorizedAdmin();

        validateCommunityAccess(
                currentUser,
                communityId
        );


        // -------------------------------------------------
        // VERIFY CYCLE BELONGS TO COMMUNITY
        // -------------------------------------------------

        billingCycleRepository
                .findByIdAndCommunityId(
                        billingCycleId,
                        communityId
                )
                .orElseThrow(() ->
                        new RuntimeException(
                                "Billing cycle not found for this community"
                        )
                );


        // -------------------------------------------------
        // GET COMMUNITY-WISE DISTRIBUTION
        // -------------------------------------------------

        return costDistributionRepository
                .findByBillingCycleIdAndBillingCycleCommunityIdOrderByAllocatedCostDesc(
                        billingCycleId,
                        communityId
                );
    }


    // =====================================================
    // CALCULATE HOUSEHOLD CONSUMPTION
    // =====================================================

    private BigDecimal getConsumptionForHousehold(
            User user,
            BillingCycle billingCycle
    ) {

        List<MeterReading> readings =
                meterReadingRepository
                        .findByResidentIdAndReadingDateBetweenOrderByReadingDateDesc(
                                user.getId(),
                                billingCycle.getStartDate(),
                                billingCycle.getEndDate()
                        );


        if (readings.isEmpty()) {

            return BigDecimal.ZERO;
        }


        BigDecimal totalConsumption =
                BigDecimal.ZERO;


        for (MeterReading reading :
                readings) {

            if (reading.getMonthlyUsage() != null &&
                    reading.getMonthlyUsage() > 0) {

                totalConsumption =
                        totalConsumption.add(
                                BigDecimal.valueOf(
                                        reading.getMonthlyUsage()
                                )
                        );
            }
        }


        return totalConsumption.setScale(
                2,
                RoundingMode.HALF_UP
        );
    }


    // =====================================================
    // REQUEST VALIDATION
    // =====================================================

    private void validateRequest(
            CostDistributionRequest request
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


        if (request.getBillingCycleId() == null) {

            throw new RuntimeException(
                    "Billing cycle ID is required"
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
                    "Only community admins can access cost distribution"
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
                currentUser
                        .getCommunity()
                        .getId();


        if (!currentCommunityId.equals(
                requestedCommunityId
        )) {

            throw new RuntimeException(
                    "You cannot access another community's cost distribution"
            );
        }
    }
}