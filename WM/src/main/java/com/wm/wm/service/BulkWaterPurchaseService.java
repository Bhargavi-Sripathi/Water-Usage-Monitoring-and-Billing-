package com.wm.wm.service;

import com.wm.wm.dto.BulkWaterPurchaseRequest;
import com.wm.wm.entity.BillingCycle;
import com.wm.wm.entity.BulkWaterPurchase;
import com.wm.wm.entity.Community;
import com.wm.wm.entity.User;
import com.wm.wm.repository.BillingCycleRepository;
import com.wm.wm.repository.BulkWaterPurchaseRepository;
import com.wm.wm.repository.CommunityRepository;
import com.wm.wm.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
public class BulkWaterPurchaseService {

    private final BulkWaterPurchaseRepository bulkWaterPurchaseRepository;
    private final CommunityRepository communityRepository;
    private final BillingCycleRepository billingCycleRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;
    private final EmailService emailService;


    public BulkWaterPurchaseService(
            BulkWaterPurchaseRepository bulkWaterPurchaseRepository,
            CommunityRepository communityRepository,
            BillingCycleRepository billingCycleRepository,
            UserRepository userRepository,
            NotificationService notificationService,
            EmailService emailService
    ) {
        this.bulkWaterPurchaseRepository = bulkWaterPurchaseRepository;
        this.communityRepository = communityRepository;
        this.billingCycleRepository = billingCycleRepository;
        this.userRepository = userRepository;
        this.notificationService = notificationService;
        this.emailService = emailService;
    }


    // ============================================================
    // CREATE PURCHASE
    // ============================================================

    @Transactional
    public BulkWaterPurchase createPurchase(
            BulkWaterPurchaseRequest request
    ) {

        validateRequest(request);

        Community community =
                communityRepository
                        .findById(request.getCommunityId())
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Community not found"
                                )
                        );


        BillingCycle billingCycle = null;

        if (request.getBillingCycleId() != null) {

            billingCycle =
                    billingCycleRepository
                            .findByIdAndCommunityId(
                                    request.getBillingCycleId(),
                                    request.getCommunityId()
                            )
                            .orElseThrow(() ->
                                    new RuntimeException(
                                            "Billing cycle not found for this community"
                                    )
                            );
        }


        BigDecimal totalCost =
                calculateTotalCost(
                        request.getVolumeLiters(),
                        request.getUnitCost()
                );


        BulkWaterPurchase purchase =
                new BulkWaterPurchase();

        purchase.setCommunity(community);

        purchase.setBillingCycle(billingCycle);

        purchase.setPurchaseType(
                request.getPurchaseType()
                        .trim()
                        .toUpperCase()
        );

        purchase.setPurchaseDate(
                request.getPurchaseDate()
        );

        purchase.setVolumeLiters(
                request.getVolumeLiters()
        );

        purchase.setUnitCost(
                request.getUnitCost()
        );

        purchase.setTotalCost(
                totalCost
        );

        purchase.setSupplierName(
                request.getSupplierName()
        );

        purchase.setReferenceNumber(
                request.getReferenceNumber()
        );

        purchase.setNotes(
                request.getNotes()
        );


        // Save the bulk water purchase

        BulkWaterPurchase savedPurchase =
                bulkWaterPurchaseRepository.save(
                        purchase
                );


        // ========================================================
        // CREATE NOTIFICATION FOR ALL RESIDENTS
        // ========================================================

        List<User> residents =
                userRepository.findByCommunityIdAndRole(
                        community.getId(),
                        "RESIDENT"
                );


        String supplierName =
                savedPurchase.getSupplierName();

        if (supplierName == null ||
                supplierName.isBlank()) {

            supplierName = "Not provided";
        }


        String billingCycleName =
                billingCycle != null
                        ? billingCycle.getCycleName()
                        : "Not assigned";


        String message =
                "A bulk water purchase of "
                        + savedPurchase.getVolumeLiters()
                        + " L has been recorded for your community. "
                        + "Purchase type: "
                        + savedPurchase.getPurchaseType()
                        + ". Supplier: "
                        + supplierName
                        + ". Billing cycle: "
                        + billingCycleName
                        + ". Total cost: ₹"
                        + savedPurchase.getTotalCost()
                        + ".";


        for (User resident : residents) {

            // ----------------------------------------------------
            // CREATE IN-APP NOTIFICATION
            // ----------------------------------------------------

            notificationService.createNotification(
                    community,
                    resident,
                    "BULK_WATER_PURCHASE",
                    "Bulk Water Purchase Recorded",
                    message,
                    "INFO"
            );


            // ----------------------------------------------------
            // SEND EMAIL
            // ----------------------------------------------------

            emailService.sendBulkWaterPurchaseEmail(
                    resident.getEmail(),
                    resident.getFullName(),
                    savedPurchase.getPurchaseDate().toString(),
                    savedPurchase.getVolumeLiters().toString(),
                    savedPurchase.getPurchaseType(),
                    supplierName,
                    billingCycleName,
                    savedPurchase.getTotalCost().toString(),
                    community.getCommunityName()
            );
        }


        return savedPurchase;
    }


    // ============================================================
    // GET ALL PURCHASES FOR COMMUNITY
    // ============================================================

    public List<BulkWaterPurchase> getPurchases(
            Long communityId
    ) {

        if (communityId == null) {
            throw new RuntimeException(
                    "Community ID is required"
            );
        }

        return bulkWaterPurchaseRepository
                .findByCommunityIdOrderByPurchaseDateDesc(
                        communityId
                );
    }


    // ============================================================
    // GET PURCHASES FOR A BILLING CYCLE
    // ============================================================

    public List<BulkWaterPurchase> getPurchasesByCycle(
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


        // Make sure the cycle belongs to this community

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


        return bulkWaterPurchaseRepository
                .findByCommunityIdAndBillingCycleIdOrderByPurchaseDateDesc(
                        communityId,
                        billingCycleId
                );
    }


    // ============================================================
    // GET SINGLE PURCHASE
    // ============================================================

    public BulkWaterPurchase getPurchase(
            Long communityId,
            Long purchaseId
    ) {

        if (communityId == null) {
            throw new RuntimeException(
                    "Community ID is required"
            );
        }

        if (purchaseId == null) {
            throw new RuntimeException(
                    "Purchase ID is required"
            );
        }


        return bulkWaterPurchaseRepository
                .findByIdAndCommunityId(
                        purchaseId,
                        communityId
                )
                .orElseThrow(() ->
                        new RuntimeException(
                                "Bulk water purchase not found"
                        )
                );
    }


    // ============================================================
    // UPDATE PURCHASE
    // ============================================================

    @Transactional
    public BulkWaterPurchase updatePurchase(
            Long communityId,
            Long purchaseId,
            BulkWaterPurchaseRequest request
    ) {

        validateRequest(request);

        if (communityId == null) {
            throw new RuntimeException(
                    "Community ID is required"
            );
        }


        // Make sure request community matches URL community

        if (!communityId.equals(
                request.getCommunityId()
        )) {

            throw new RuntimeException(
                    "Community mismatch"
            );
        }


        BulkWaterPurchase purchase =
                bulkWaterPurchaseRepository
                        .findByIdAndCommunityId(
                                purchaseId,
                                communityId
                        )
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Bulk water purchase not found"
                                )
                        );


        BillingCycle billingCycle = null;

        if (request.getBillingCycleId() != null) {

            billingCycle =
                    billingCycleRepository
                            .findByIdAndCommunityId(
                                    request.getBillingCycleId(),
                                    communityId
                            )
                            .orElseThrow(() ->
                                    new RuntimeException(
                                            "Billing cycle not found for this community"
                                    )
                            );
        }


        BigDecimal totalCost =
                calculateTotalCost(
                        request.getVolumeLiters(),
                        request.getUnitCost()
                );


        purchase.setBillingCycle(
                billingCycle
        );

        purchase.setPurchaseType(
                request.getPurchaseType()
                        .trim()
                        .toUpperCase()
        );

        purchase.setPurchaseDate(
                request.getPurchaseDate()
        );

        purchase.setVolumeLiters(
                request.getVolumeLiters()
        );

        purchase.setUnitCost(
                request.getUnitCost()
        );

        purchase.setTotalCost(
                totalCost
        );

        purchase.setSupplierName(
                request.getSupplierName()
        );

        purchase.setReferenceNumber(
                request.getReferenceNumber()
        );

        purchase.setNotes(
                request.getNotes()
        );


        return bulkWaterPurchaseRepository.save(
                purchase
        );
    }


    // ============================================================
    // DELETE PURCHASE
    // ============================================================

    @Transactional
    public void deletePurchase(
            Long communityId,
            Long purchaseId
    ) {

        BulkWaterPurchase purchase =
                bulkWaterPurchaseRepository
                        .findByIdAndCommunityId(
                                purchaseId,
                                communityId
                        )
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Bulk water purchase not found"
                                )
                        );


        bulkWaterPurchaseRepository.delete(
                purchase
        );
    }


    // ============================================================
    // CALCULATE TOTAL COST
    // ============================================================

    private BigDecimal calculateTotalCost(
            BigDecimal volumeLiters,
            BigDecimal unitCost
    ) {

        return volumeLiters
                .multiply(unitCost)
                .setScale(
                        2,
                        RoundingMode.HALF_UP
                );
    }


    // ============================================================
    // VALIDATION
    // ============================================================

    private void validateRequest(
            BulkWaterPurchaseRequest request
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


        if (request.getPurchaseType() == null ||
                request.getPurchaseType().isBlank()) {

            throw new RuntimeException(
                    "Purchase type is required"
            );
        }


        String purchaseType =
                request.getPurchaseType()
                        .trim()
                        .toUpperCase();


        if (!purchaseType.equals("TANKER") &&
                !purchaseType.equals("MUNICIPAL") &&
                !purchaseType.equals("OTHERS")) {

            throw new RuntimeException(
                    "Purchase type must be TANKER, MUNICIPAL or OTHERS"
            );
        }


        if (request.getPurchaseDate() == null) {
            throw new RuntimeException(
                    "Purchase date is required"
            );
        }


        if (request.getVolumeLiters() == null) {

            throw new RuntimeException(
                    "Volume in liters is required"
            );
        }


        if (request.getVolumeLiters()
                .compareTo(BigDecimal.ZERO) <= 0) {

            throw new RuntimeException(
                    "Volume must be greater than zero"
            );
        }


        if (request.getUnitCost() == null) {

            throw new RuntimeException(
                    "Unit cost is required"
            );
        }


        if (request.getUnitCost()
                .compareTo(BigDecimal.ZERO) < 0) {

            throw new RuntimeException(
                    "Unit cost cannot be negative"
            );
        }
    }
}