package com.wm.wm.service;

import com.wm.wm.dto.InvoiceGenerationRequest;
import com.wm.wm.entity.BillingCycle;
import com.wm.wm.entity.CostDistribution;
import com.wm.wm.entity.Invoice;
import com.wm.wm.entity.InvoiceItem;
import com.wm.wm.entity.TariffPlan;
import com.wm.wm.entity.TariffTier;
import com.wm.wm.entity.User;
import com.wm.wm.repository.BillingCycleRepository;
import com.wm.wm.repository.CostDistributionRepository;
import com.wm.wm.repository.InvoiceItemRepository;
import com.wm.wm.repository.InvoiceRepository;
import com.wm.wm.repository.TariffPlanRepository;
import com.wm.wm.repository.TariffTierRepository;
import com.wm.wm.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.wm.wm.repository.WaterRateSettingRepository;
import com.wm.wm.entity.WaterRateSetting;


import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class InvoiceService {

    private final WaterRateSettingRepository waterRateSettingRepository;
    private final InvoiceRepository invoiceRepository;
    private final InvoiceItemRepository invoiceItemRepository;
    private final BillingCycleRepository billingCycleRepository;
    private final CostDistributionRepository costDistributionRepository;
    private final UserRepository userRepository;
    private final TariffPlanRepository tariffPlanRepository;
    private final TariffTierRepository tariffTierRepository;
    private final LateFeeService lateFeeService;
    private final NotificationService notificationService;
    private final ResidentBillPdfService residentBillPdfService;
    private final EmailService emailService;
    private final AuthenticationService authenticationService;
    private final RecommendationService recommendationService;

    public InvoiceService(
            InvoiceRepository invoiceRepository,
            InvoiceItemRepository invoiceItemRepository,
            BillingCycleRepository billingCycleRepository,
            CostDistributionRepository costDistributionRepository,
            UserRepository userRepository,
            TariffPlanRepository tariffPlanRepository,
            TariffTierRepository tariffTierRepository,
            LateFeeService lateFeeService,
            NotificationService notificationService,

            EmailService emailService,
            AuthenticationService authenticationService,
            RecommendationService recommendationService,
            ResidentBillPdfService residentBillPdfService,
            WaterRateSettingRepository waterRateSettingRepository
    ) {
        this.invoiceRepository = invoiceRepository;
        this.invoiceItemRepository = invoiceItemRepository;
        this.billingCycleRepository = billingCycleRepository;
        this.costDistributionRepository = costDistributionRepository;
        this.userRepository = userRepository;
        this.tariffPlanRepository = tariffPlanRepository;
        this.tariffTierRepository = tariffTierRepository;
        this.lateFeeService = lateFeeService;
        this.notificationService = notificationService;
        this.residentBillPdfService = residentBillPdfService;
        this.emailService = emailService;
        this.authenticationService = authenticationService;
        this.recommendationService = recommendationService;
        this.waterRateSettingRepository = waterRateSettingRepository;

    }

    @Transactional
    public List<Invoice> generateInvoices(
            InvoiceGenerationRequest request
    ) {
        validateRequest(request);

        User currentUser = getAuthorizedAdmin();

        Long communityId = request.getCommunityId();

        validateCommunityAccess(
                currentUser,
                communityId
        );

        Long billingCycleId =
                request.getBillingCycleId();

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

        if ("ARCHIVED".equalsIgnoreCase(
                billingCycle.getStatus()
        )) {
            throw new RuntimeException(
                    "Cannot generate invoices for an archived cycle"
            );
        }

        List<CostDistribution> distributions =
                costDistributionRepository
                        .findByBillingCycleIdAndBillingCycleCommunityIdOrderByAllocatedCostDesc(
                                billingCycleId,
                                communityId
                        );

        if (distributions.isEmpty()) {
            throw new RuntimeException(
                    "Cost distribution not found for this billing cycle"
            );
        }

        List<TariffPlan> tariffPlans =
                tariffPlanRepository
                        .findByCommunityIdOrderByCreatedAtDesc(
                                communityId
                        );

        TariffPlan activePlan =
                tariffPlans.stream()
                        .filter(
                                plan ->
                                        Boolean.TRUE.equals(
                                                plan.getActive()
                                        )
                        )
                        .findFirst()
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "No active tariff plan found for this community"
                                )
                        );

        List<TariffTier> tiers =
                tariffTierRepository
                        .findByTariffPlanIdOrderByTierNumberAsc(
                                activePlan.getId()
                        );

        if (tiers.isEmpty()) {
            throw new RuntimeException(
                    "No tariff tiers found for active tariff plan"
            );
        }

        List<Invoice> generatedInvoices =
                new ArrayList<>();

        for (CostDistribution distribution : distributions) {

            User user = distribution.getUser();

            if (user == null) {
                throw new RuntimeException(
                        "Household information not found"
                );
            }

            if (user.getCommunity() == null ||
                    !communityId.equals(
                            user.getCommunity().getId()
                    )) {
                throw new RuntimeException(
                        "Household does not belong to this community"
                );
            }

            BigDecimal consumption =
                    distribution.getConsumptionKl();

            if (consumption == null) {
                consumption = BigDecimal.ZERO;
            }

            consumption =
                    consumption.setScale(
                            2,
                            RoundingMode.HALF_UP
                    );

            BigDecimal baseWaterRate =
                    waterRateSettingRepository
                            .findByCommunityId(communityId)
                            .map(WaterRateSetting::getBaseWaterRate)
                            .orElse(new BigDecimal("5.00"));

            BigDecimal baseWaterPrice = consumption
                    .multiply(baseWaterRate)
                    .setScale(2, RoundingMode.HALF_UP);

            Map<TariffTier, BigDecimal> tierAmounts =
                    calculateTierAmounts(consumption, tiers);

            BigDecimal tariffCharge =
                    tierAmounts.values()
                            .stream()
                            .reduce(
                                    BigDecimal.ZERO,
                                    BigDecimal::add
                            )
                            .setScale(
                                    2,
                                    RoundingMode.HALF_UP
                            );

            BigDecimal communityWaterCost = distribution.getAllocatedCost();

            if (communityWaterCost == null) {
                communityWaterCost = BigDecimal.ZERO;
            }

            communityWaterCost = communityWaterCost.setScale(
                    2,
                    RoundingMode.HALF_UP
            );

            BigDecimal adjustment = BigDecimal.ZERO;

            BigDecimal totalAmount = baseWaterPrice
                    .add(tariffCharge)
                    .add(communityWaterCost)
                    .add(adjustment)
                    .setScale(2, RoundingMode.HALF_UP);



            Invoice invoice =
                    invoiceRepository
                            .findByBillingCycleIdAndUserId(
                                    billingCycleId,
                                    user.getId()
                            )
                            .stream()
                            .findFirst()
                            .orElse(null);

            if (invoice != null &&
                    "PAID".equalsIgnoreCase(invoice.getStatus())) {

                generatedInvoices.add(invoice);
                continue;
            }

            boolean newInvoice = false;

            if (invoice == null) {

                invoice = new Invoice();

                newInvoice = true;

                invoice.setInvoiceNumber(
                        generateInvoiceNumber(
                                billingCycleId,
                                user.getId()
                        )
                );

                invoice.setBillingCycle(
                        billingCycle
                );

                invoice.setUser(user);
            }

            invoice.setFlatNumber(
                    user.getFlatNumber()
            );

            invoice.setConsumptionKl(
                    consumption
            );

            invoice.setBaseWaterRate(
                    baseWaterRate
            );

            invoice.setBaseWaterPrice(
                    baseWaterPrice
            );

            invoice.setWaterCharge(
                    tariffCharge
            );

            invoice.setSharedAreaCharge(
                    communityWaterCost
            );

            invoice.setAdjustment(
                    adjustment
            );

            invoice.setTotalAmount(
                    totalAmount
            );
            invoice.setDueDate(
                    billingCycle.getDueDate()
            );

            if (invoice.getStatus() == null ||
                    invoice.getStatus().isBlank()) {

                invoice.setStatus("UNPAID");
            }

            Invoice savedInvoice =
                    invoiceRepository.save(
                            invoice
                    );

            invoiceItemRepository
                    .deleteByInvoiceId(
                            savedInvoice.getId()
                    );

            InvoiceItem baseWaterItem = new InvoiceItem();

            baseWaterItem.setInvoice(
                    savedInvoice
            );

            baseWaterItem.setItemType(
                    "BASE_WATER"
            );

            baseWaterItem.setDescription(
                    "Base water charge"
            );

            baseWaterItem.setQuantity(
                    consumption
            );

            baseWaterItem.setRate(
                    baseWaterRate
            );

            baseWaterItem.setAmount(
                    baseWaterPrice
            );

            invoiceItemRepository.save(
                    baseWaterItem
            );


            // Save applied tariff tier breakdown
            for (Map.Entry<TariffTier, BigDecimal> entry
                    : tierAmounts.entrySet()) {

                TariffTier tier = entry.getKey();
                BigDecimal tierAmount = entry.getValue();

                BigDecimal from = tier.getFromKl();
                BigDecimal to = tier.getToKl();
                BigDecimal rate = tier.getRatePerKl();

                BigDecimal applicableVolume =
                        tierAmount.compareTo(BigDecimal.ZERO) > 0
                                ? tierAmount.divide(
                                rate,
                                2,
                                RoundingMode.HALF_UP
                        )
                                : BigDecimal.ZERO;

                InvoiceItem tierItem = new InvoiceItem();

                tierItem.setInvoice(savedInvoice);
                tierItem.setItemType("TARIFF");

                tierItem.setDescription(
                        "Tier " + tier.getTierNumber()
                );

                tierItem.setQuantity(
                        applicableVolume.setScale(
                                2,
                                RoundingMode.HALF_UP
                        )
                );

                tierItem.setRate(
                        rate.setScale(
                                2,
                                RoundingMode.HALF_UP
                        )
                );

                tierItem.setAmount(
                        tierAmount.setScale(
                                2,
                                RoundingMode.HALF_UP
                        )
                );

                invoiceItemRepository.save(tierItem);
            }

            InvoiceItem sharedItem =
                    new InvoiceItem();

            sharedItem.setInvoice(
                    savedInvoice
            );

            sharedItem.setItemType(
                    "SHARED_AREA"
            );

            sharedItem.setDescription(
                    "Community water cost allocation"
            );

            sharedItem.setQuantity(
                    BigDecimal.ONE
            );

            sharedItem.setRate(
                    communityWaterCost
            );

            sharedItem.setAmount(
                    communityWaterCost
            );

            invoiceItemRepository.save(
                    sharedItem
            );

            savedInvoice =
                    lateFeeService.applyLateFee(
                            savedInvoice.getId()
                    );

            generatedInvoices.add(
                    savedInvoice
            );

            // -------------------------------------------------
// GENERATE PERSONALIZED WATER-SAVING RECOMMENDATIONS
// -------------------------------------------------

            if (newInvoice) {

                recommendationService.generateAfterBillGeneration(
                        savedInvoice
                );
            }

            if (newInvoice) {

                String message =
                        "Your water bill for "
                                + billingCycle.getCycleName()
                                + " has been generated. "
                                + "Total amount: ₹"
                                + savedInvoice.getTotalAmount()
                                + ". Due date: "
                                + savedInvoice.getDueDate()
                                + ".";

                notificationService.createNotification(
                        billingCycle.getCommunity(),
                        user,
                        "BILL_GENERATED",
                        "Bill Generated",
                        message,
                        "INFO"
                );

                try {

                    byte[] pdfBytes =
                            residentBillPdfService
                                    .generateBillPdf(
                                            user.getId(),
                                            savedInvoice.getId()
                                    );

                    emailService
                            .sendBillGeneratedEmail(
                                    user.getEmail(),
                                    user.getFullName(),
                                    billingCycle.getCycleName(),
                                    savedInvoice
                                            .getTotalAmount()
                                            .setScale(
                                                    2,
                                                    RoundingMode.HALF_UP
                                            )
                                            .toPlainString(),
                                    savedInvoice.getDueDate() != null
                                            ? savedInvoice
                                            .getDueDate()
                                            .toString()
                                            : "-",
                                    savedInvoice.getStatus(),
                                    billingCycle
                                            .getCommunity()
                                            .getCommunityName(),
                                    pdfBytes,
                                    savedInvoice
                                            .getInvoiceNumber()
                            );

                } catch (Exception e) {

                    System.err.println(
                            "Unable to send bill generated email to "
                                    + user.getEmail()
                                    + ": "
                                    + e.getMessage()
                    );
                }
            }
        }

        return generatedInvoices;
    }

    public List<Invoice> getInvoices(
            Long communityId
    ) {

        User currentUser =
                getAuthorizedAdmin();

        validateCommunityAccess(
                currentUser,
                communityId
        );

        return invoiceRepository
                .findByBillingCycleCommunityIdOrderByGeneratedAtDesc(
                        communityId
                );
    }

    public List<Invoice> getResidentInvoices(
            Long residentId
    ) {

        if (residentId == null) {
            throw new RuntimeException(
                    "Resident ID is required"
            );
        }

        User currentUser =
                authenticationService.getCurrentUser();

        if (!"RESIDENT".equalsIgnoreCase(
                currentUser.getRole()
        )) {

            throw new RuntimeException(
                    "Only residents can access resident invoices"
            );
        }

        if (!residentId.equals(
                currentUser.getId()
        )) {

            throw new RuntimeException(
                    "You cannot access another resident's invoices"
            );
        }

        return invoiceRepository
                .findByUserIdOrderByGeneratedAtDesc(
                        residentId
                );
    }

    public List<Invoice> getInvoicesByCycle(
            Long communityId,
            Long billingCycleId
    ) {

        User currentUser =
                getAuthorizedAdmin();

        validateCommunityAccess(
                currentUser,
                communityId
        );

        if (billingCycleId == null) {
            throw new RuntimeException(
                    "Billing cycle ID is required"
            );
        }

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

        return invoiceRepository
                .findByBillingCycleIdAndBillingCycleCommunityIdOrderByGeneratedAtDesc(
                        billingCycleId,
                        communityId
                );
    }

    public Invoice getInvoice(
            Long communityId,
            Long invoiceId
    ) {

        User currentUser =
                getAuthorizedAdmin();

        validateCommunityAccess(
                currentUser,
                communityId
        );

        if (invoiceId == null) {
            throw new RuntimeException(
                    "Invoice ID is required"
            );
        }

        return invoiceRepository
                .findByIdAndBillingCycleCommunityId(
                        invoiceId,
                        communityId
                )
                .orElseThrow(() ->
                        new RuntimeException(
                                "Invoice not found"
                        )
                );
    }

    private User getAuthorizedAdmin() {

        User currentUser =
                authenticationService.getCurrentUser();

        if (!"ADMIN".equalsIgnoreCase(
                currentUser.getRole()
        )) {

            throw new RuntimeException(
                    "Only community admins can access invoices"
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
                currentUser.getCommunity().getId();

        if (!currentCommunityId.equals(
                requestedCommunityId
        )) {

            throw new RuntimeException(
                    "You cannot access another community's invoices"
            );
        }
    }
    private Map<TariffTier, BigDecimal> calculateTierAmounts(
            BigDecimal consumption,
            List<TariffTier> tiers
    ) {

        Map<TariffTier, BigDecimal> tierAmounts =
                new LinkedHashMap<>();

        if (consumption == null ||
                consumption.compareTo(BigDecimal.ZERO) <= 0) {

            return tierAmounts;
        }

        for (TariffTier tier : tiers) {

            BigDecimal from = tier.getFromKl();
            BigDecimal to = tier.getToKl();
            BigDecimal rate = tier.getRatePerKl();

            if (from == null || rate == null) {
                continue;
            }

            BigDecimal applicableVolume;

            if (to == null) {

                applicableVolume =
                        consumption.compareTo(from) > 0
                                ? consumption.subtract(from)
                                : BigDecimal.ZERO;

            } else {

                BigDecimal upperLimit =
                        consumption.min(to);

                applicableVolume =
                        upperLimit.compareTo(from) > 0
                                ? upperLimit.subtract(from)
                                : BigDecimal.ZERO;
            }

            if (applicableVolume.compareTo(BigDecimal.ZERO) <= 0) {
                continue;
            }

            BigDecimal tierAmount =
                    applicableVolume
                            .multiply(rate)
                            .setScale(
                                    2,
                                    RoundingMode.HALF_UP
                            );

            tierAmounts.put(
                    tier,
                    tierAmount
            );
        }

        return tierAmounts;
    }

    private BigDecimal calculateAverageRate(
            BigDecimal quantity,
            BigDecimal amount
    ) {

        if (quantity == null ||
                quantity.compareTo(
                        BigDecimal.ZERO
                ) <= 0) {

            return BigDecimal.ZERO
                    .setScale(
                            2,
                            RoundingMode.HALF_UP
                    );
        }

        return amount.divide(
                quantity,
                2,
                RoundingMode.HALF_UP
        );
    }

    private String generateInvoiceNumber(
            Long billingCycleId,
            Long userId
    ) {

        return "WM-"
                + billingCycleId
                + "-"
                + userId
                + "-"
                + System.currentTimeMillis();
    }

    private void validateRequest(
            InvoiceGenerationRequest request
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

}