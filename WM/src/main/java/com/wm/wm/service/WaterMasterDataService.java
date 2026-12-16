package com.wm.wm.service;

import com.wm.wm.entity.*;
import com.wm.wm.repository.*;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

@Service
public class WaterMasterDataService {

    private final UserRepository userRepository;
    private final InvoiceRepository invoiceRepository;
    private final PaymentRepository paymentRepository;
    private final MeterReadingRepository meterReadingRepository;
    private final BillingCycleRepository billingCycleRepository;
    private final BulkWaterPurchaseRepository bulkWaterPurchaseRepository;
    private final TariffPlanRepository tariffPlanRepository;
    private final TariffTierRepository tariffTierRepository;
    private final NotificationRepository notificationRepository;
    private final CostDistributionRepository costDistributionRepository;
    private final HouseholdBillingProfileRepository householdBillingProfileRepository;
    private final AlertSettingRepository alertSettingRepository;
    private final PaymentDelaySlabRepository paymentDelaySlabRepository;

    public WaterMasterDataService(
            UserRepository userRepository,
            InvoiceRepository invoiceRepository,
            PaymentRepository paymentRepository,
            MeterReadingRepository meterReadingRepository,
            BillingCycleRepository billingCycleRepository,
            BulkWaterPurchaseRepository bulkWaterPurchaseRepository,
            TariffPlanRepository tariffPlanRepository,
            TariffTierRepository tariffTierRepository,
            NotificationRepository notificationRepository,
            CostDistributionRepository costDistributionRepository,
            HouseholdBillingProfileRepository householdBillingProfileRepository,
            AlertSettingRepository alertSettingRepository,
            PaymentDelaySlabRepository paymentDelaySlabRepository
    ) {
        this.userRepository = userRepository;
        this.invoiceRepository = invoiceRepository;
        this.paymentRepository = paymentRepository;
        this.meterReadingRepository = meterReadingRepository;
        this.billingCycleRepository = billingCycleRepository;
        this.bulkWaterPurchaseRepository = bulkWaterPurchaseRepository;
        this.tariffPlanRepository = tariffPlanRepository;
        this.tariffTierRepository = tariffTierRepository;
        this.notificationRepository = notificationRepository;
        this.costDistributionRepository = costDistributionRepository;
        this.householdBillingProfileRepository =
                householdBillingProfileRepository;
        this.alertSettingRepository = alertSettingRepository;
        this.paymentDelaySlabRepository = paymentDelaySlabRepository;
    }

    // =========================================================
    // MAIN AUTHORIZED DATA ENTRY POINT
    // =========================================================

    public String getAuthorizedData(
            WaterMasterToolRequest toolRequest,
            User currentUser
    ) {

        if (toolRequest == null || currentUser == null) {
            return null;
        }

        if (toolRequest.toolName() == null
                || !"watermaster_data".equals(toolRequest.toolName())) {
            return null;
        }

        if (currentUser.getCommunity() == null
                || currentUser.getCommunity().getId() == null) {
            return null;
        }

        Long userId = currentUser.getId();
        Long communityId = currentUser.getCommunity().getId();

        String arguments = toolRequest.argumentsJson();

        if (arguments == null || arguments.isBlank()) {
            return null;
        }

        String domain = extractString(arguments, "domain");
        String entity = extractString(arguments, "entity");
        String action = extractString(arguments, "action");
        String scope = extractString(arguments, "scope");
        String timeType = extractString(arguments, "timeType");

        Integer month = extractInteger(arguments, "month");
        Integer year = extractInteger(arguments, "year");

        /*
         * Semantic information understood by Groq.
         *
         * IMPORTANT:
         * This is NOT used with keyword matching.
         *
         * It is simply preserved as context so that the final AI
         * response knows what information the user requested.
         */
        String requestedInformation =
                extractString(arguments, "requestedInformation");

        String requestedCommunityName =
                extractString(arguments, "communityName");

        /*
         * =========================================================
         * COMMUNITY AUTHORIZATION
         * =========================================================
         */

        String authorizedCommunityName =
                currentUser.getCommunity().getCommunityName();

        if (requestedCommunityName != null
                && !requestedCommunityName.isBlank()) {

            if (authorizedCommunityName == null
                    || !normalizeCommunityName(
                    authorizedCommunityName
            ).equals(
                    normalizeCommunityName(
                            requestedCommunityName
                    )
            )) {

                System.out.println(
                        "DEBUG - Unauthorized community requested: ["
                                + requestedCommunityName
                                + "]"
                );

                System.out.println(
                        "DEBUG - Authorized community: ["
                                + authorizedCommunityName
                                + "]"
                );

                return null;
            }
        }

        /*
         * =========================================================
         * ROLE + SCOPE AUTHORIZATION
         * =========================================================
         */

        if ("RESIDENT".equalsIgnoreCase(currentUser.getRole())) {

            if ("COMMUNITY_NAME".equalsIgnoreCase(domain)
                    || "COMMUNITYNAME".equalsIgnoreCase(domain)) {

                scope = "CURRENT_USER";

            } else if (!"CURRENT_USER".equalsIgnoreCase(scope)) {

                return null;
            }

        } else if ("ADMIN".equalsIgnoreCase(currentUser.getRole())) {

            if ("COMMUNITY_NAME".equalsIgnoreCase(domain)
                    || "COMMUNITYNAME".equalsIgnoreCase(domain)) {

                scope = "CURRENT_COMMUNITY";

            } else if (!"CURRENT_COMMUNITY".equalsIgnoreCase(scope)) {

                return null;
            }

        } else {

            return null;
        }

        /*
         * =========================================================
         * RESIDENT DATA
         * =========================================================
         */

        if ("RESIDENT".equalsIgnoreCase(currentUser.getRole())) {

            return getResidentData(
                    userId,
                    communityId,
                    domain,
                    entity,
                    action,
                    timeType,
                    month,
                    year,
                    requestedInformation
            );
        }

        /*
         * =========================================================
         * COMMUNITY ADMIN DATA
         * =========================================================
         */

        if ("ADMIN".equalsIgnoreCase(currentUser.getRole())) {

            String data = getCommunityData(
                    userId,
                    communityId,
                    domain,
                    entity,
                    action,
                    timeType,
                    month,
                    year,
                    requestedInformation,
                    currentUser
            );

            /*
             * Always attach the authenticated community.
             *
             * The community is obtained from the logged-in user's
             * database record, NOT from the user's question.
             */

            if (data != null && !data.isBlank()) {

                return "Authorized Community: "
                        + authorizedCommunityName
                        + "\n\n"
                        + data;
            }

            return data;
        }

        return null;
    }

    // =========================================================
    // RESIDENT DATA
    // =========================================================

    private String getResidentData(
            Long userId,
            Long communityId,
            String domain,
            String entity,
            String action,
            String timeType,
            Integer month,
            Integer year,
            String requestedInformation
    ) {

        String normalizedDomain =
                normalize(domain, entity, action);

        if (isAny(
                normalizedDomain,
                "BILLING",
                "BILL",
                "INVOICE"
        )) {

            return getResidentInvoices(
                    userId,
                    timeType,
                    month,
                    year,
                    requestedInformation
            );
        }

        if (isAny(
                normalizedDomain,
                "PAYMENT",
                "PAYMENTS"
        )) {

            return getResidentPayments(
                    userId,
                    timeType,
                    month,
                    year,
                    requestedInformation
            );
        }

        if (isAny(
                normalizedDomain,
                "METER",
                "METER_READING",
                "METER_READINGS"
        )) {

            return getResidentMeterReadings(
                    userId,
                    timeType,
                    month,
                    year,
                    requestedInformation
            );
        }

        if (isAny(
                normalizedDomain,
                "WATER_USAGE",
                "USAGE"
        )) {

            return getResidentMeterReadings(
                    userId,
                    timeType,
                    month,
                    year,
                    requestedInformation
            );
        }

        if (isAny(
                normalizedDomain,
                "NOTIFICATION",
                "NOTIFICATIONS"
        )) {

            return getResidentNotifications(
                    communityId,
                    userId
            );
        }

        if (isAny(
                normalizedDomain,
                "HOUSEHOLD",
                "HOUSEHOLDS"
        )) {

            return getHouseholdProfile(userId);
        }

        return null;
    }

    // =========================================================
    // COMMUNITY ADMIN DATA
    // =========================================================

    private String getCommunityData(
            Long userId,
            Long communityId,
            String domain,
            String entity,
            String action,
            String timeType,
            Integer month,
            Integer year,
            String requestedInformation,
            User currentUser
    ) {

        String normalizedDomain =
                normalize(domain, entity, action);

        if (isAny(
                normalizedDomain,
                "COMMUNITY_NAME",
                "COMMUNITYNAME"
        )) {

            return getCommunityName(currentUser);
        }

        if (isAny(
                normalizedDomain,
                "COMMUNITY",
                "RESIDENT",
                "RESIDENTS"
        )) {

            return getCommunityResidents(communityId);
        }

        if (isAny(
                normalizedDomain,
                "BILLING",
                "BILL",
                "INVOICE"
        )) {

            return getCommunityInvoices(
                    communityId,
                    timeType,
                    month,
                    year,
                    requestedInformation
            );
        }

        if (isAny(
                normalizedDomain,
                "PAYMENT",
                "PAYMENTS"
        )) {

            return getCommunityPayments(
                    communityId,
                    timeType,
                    month,
                    year,
                    requestedInformation
            );
        }

        if (isAny(
                normalizedDomain,
                "WATER_USAGE",
                "USAGE",
                "METER",
                "METER_READING"
        )) {

            return getCommunityUsage(
                    communityId,
                    timeType,
                    month,
                    year,
                    requestedInformation
            );
        }

        if (isAny(
                normalizedDomain,
                "TARIFF",
                "TARIFF_PLAN"
        )) {

            return getTariffs(communityId);
        }

        if (isAny(
                normalizedDomain,
                "BULK_PURCHASE",
                "BULK_WATER_PURCHASE",
                "BULK_WATER"
        )) {

            return getBulkPurchases(
                    communityId,
                    timeType,
                    month,
                    year
            );
        }

        if (isAny(
                normalizedDomain,
                "BILLING_CYCLE",
                "BILLING_CYCLES"
        )) {

            return getBillingCycles(communityId);
        }

        if (isAny(
                normalizedDomain,
                "NOTIFICATION",
                "NOTIFICATIONS"
        )) {

            return getCommunityNotifications(communityId);
        }

        if (isAny(
                normalizedDomain,
                "COST_DISTRIBUTION",
                "DISTRIBUTION"
        )) {

            return getCostDistributions(communityId);
        }

        if (isAny(
                normalizedDomain,
                "ALERT",
                "ALERT_SETTING",
                "ALERT_SETTINGS"
        )) {

            return getAlertSettings(communityId);
        }

        if (isAny(
                normalizedDomain,
                "PAYMENT_DELAY",
                "DELAY_SLAB",
                "DELAY_SLABS"
        )) {

            return getPaymentDelaySlabs(communityId);
        }

        return null;
    }

    // =========================================================
    // RESIDENT BILLING
    // =========================================================

    private String getResidentInvoices(
            Long userId,
            String timeType,
            Integer month,
            Integer year,
            String requestedInformation
    ) {

        List<Invoice> invoices =
                invoiceRepository
                        .findByUserIdOrderByGeneratedAtDesc(userId);

        if (invoices == null || invoices.isEmpty()) {

            return "No generated bills were found.";
        }

        List<Invoice> filtered =
                filterInvoices(
                        invoices,
                        timeType,
                        month,
                        year
                );

        if (filtered.isEmpty()) {

            return "No matching bill was found for the requested period.";
        }

        StringBuilder data =
                new StringBuilder(
                        "Authorized WaterMaster resident billing data:\n\n"
                );

        appendRequestedInformation(
                data,
                requestedInformation
        );

        for (Invoice invoice : filtered) {

            appendInvoice(
                    data,
                    invoice
            );
        }

        return data.toString();
    }

    // =========================================================
    // RESIDENT PAYMENTS
    // =========================================================

    private String getResidentPayments(
            Long userId,
            String timeType,
            Integer month,
            Integer year,
            String requestedInformation
    ) {

        List<Payment> payments =
                paymentRepository
                        .findByInvoiceUserIdOrderByPaymentDateDesc(userId);

        if (payments == null || payments.isEmpty()) {

            return "No payment records were found.";
        }

        List<Payment> filtered =
                filterPayments(
                        payments,
                        timeType,
                        month,
                        year
                );

        if (filtered.isEmpty()) {

            return "No matching payment record was found for the requested period.";
        }

        StringBuilder data =
                new StringBuilder(
                        "Authorized WaterMaster resident payment data:\n\n"
                );

        appendRequestedInformation(
                data,
                requestedInformation
        );

        for (Payment payment : filtered) {

            appendPayment(
                    data,
                    payment
            );
        }

        return data.toString();
    }

    // =========================================================
    // RESIDENT METER READINGS
    // =========================================================

    private String getResidentMeterReadings(
            Long userId,
            String timeType,
            Integer month,
            Integer year,
            String requestedInformation
    ) {

        List<MeterReading> readings;

        if ("MONTH".equalsIgnoreCase(timeType)
                && month != null) {

            int selectedYear =
                    year != null
                            ? year
                            : LocalDate.now().getYear();

            YearMonth selected =
                    YearMonth.of(
                            selectedYear,
                            month
                    );

            readings =
                    meterReadingRepository
                            .findByResidentIdAndReadingDateBetweenOrderByReadingDateDescIdDesc(
                                    userId,
                                    selected.atDay(1),
                                    selected.atEndOfMonth()
                            );

        } else if ("CURRENT".equalsIgnoreCase(timeType)) {

            LocalDate today =
                    LocalDate.now();

            readings =
                    meterReadingRepository
                            .findByResidentIdAndReadingDateBetweenOrderByReadingDateDescIdDesc(
                                    userId,
                                    today.withDayOfMonth(1),
                                    today
                            );

        } else if ("LAST_MONTH".equalsIgnoreCase(timeType)) {

            YearMonth lastMonth =
                    YearMonth.now().minusMonths(1);

            readings =
                    meterReadingRepository
                            .findByResidentIdAndReadingDateBetweenOrderByReadingDateDescIdDesc(
                                    userId,
                                    lastMonth.atDay(1),
                                    lastMonth.atEndOfMonth()
                            );

        } else {

            readings =
                    meterReadingRepository
                            .findByResidentIdOrderByReadingDateDescIdDesc(
                                    userId
                            );
        }

        if (readings == null || readings.isEmpty()) {

            return "No meter reading records were found for the requested period.";
        }

        StringBuilder data =
                new StringBuilder(
                        "Authorized WaterMaster resident meter data:\n\n"
                );

        appendRequestedInformation(
                data,
                requestedInformation
        );

        for (MeterReading reading : readings) {

            data.append("Reading Date: ")
                    .append(reading.getReadingDate())
                    .append("\n");

            data.append("Previous Reading: ")
                    .append(reading.getPreviousReading())
                    .append("\n");

            data.append("Current Reading: ")
                    .append(reading.getCurrentReading())
                    .append(" KL\n");

            data.append("Monthly Usage: ")
                    .append(reading.getMonthlyUsage())
                    .append(" KL\n\n");
        }

        return data.toString();
    }

    // =========================================================
    // RESIDENT NOTIFICATIONS
    // =========================================================

    private String getResidentNotifications(
            Long communityId,
            Long userId
    ) {

        List<Notification> notifications =
                notificationRepository
                        .findByCommunityIdAndUserIdOrderByCreatedAtDesc(
                                communityId,
                                userId
                        );

        if (notifications == null
                || notifications.isEmpty()) {

            return "No notifications were found.";
        }

        StringBuilder data =
                new StringBuilder(
                        "Authorized WaterMaster resident notifications:\n\n"
                );

        for (Notification notification : notifications) {

            data.append("Type: ")
                    .append(notification.getNotificationType())
                    .append("\n");

            data.append("Title: ")
                    .append(notification.getTitle())
                    .append("\n");

            data.append("Message: ")
                    .append(notification.getMessage())
                    .append("\n");

            data.append("Severity: ")
                    .append(notification.getSeverity())
                    .append("\n");

            data.append("Read: ")
                    .append(notification.getRead())
                    .append("\n");

            data.append("Created At: ")
                    .append(notification.getCreatedAt())
                    .append("\n\n");
        }

        return data.toString();
    }

    // =========================================================
    // HOUSEHOLD PROFILE
    // =========================================================

    private String getHouseholdProfile(Long userId) {

        return householdBillingProfileRepository
                .findByUserId(userId)
                .map(profile -> {

                    StringBuilder data =
                            new StringBuilder(
                                    "Authorized WaterMaster household billing profile:\n\n"
                            );

                    data.append("Area: ")
                            .append(profile.getAreaSqft())
                            .append("\n");

                    data.append("Has Meter: ")
                            .append(profile.getHasMeter())
                            .append("\n");

                    if (profile.getTariffPlan() != null) {

                        data.append("Tariff Plan: ")
                                .append(
                                        profile.getTariffPlan()
                                                .getPlanName()
                                )
                                .append("\n");
                    }

                    return data.toString();

                })
                .orElse(
                        "No household billing profile was found."
                );
    }

    // =========================================================
    // COMMUNITY NAME
    // =========================================================

    private String getCommunityName(User currentUser) {

        if (currentUser == null
                || currentUser.getCommunity() == null
                || currentUser.getCommunity().getCommunityName() == null
                || currentUser.getCommunity().getCommunityName().isBlank()) {

            return "Your community information could not be found.";
        }

        return "Authorized WaterMaster community information:\n\n"
                + "Community Name: "
                + currentUser.getCommunity().getCommunityName();
    }

    // =========================================================
    // COMMUNITY RESIDENTS
    // =========================================================

    private String getCommunityResidents(
            Long communityId
    ) {

        List<User> residents =
                userRepository
                        .findByCommunityIdAndRole(
                                communityId,
                                "RESIDENT"
                        );

        StringBuilder data =
                new StringBuilder(
                        "Authorized WaterMaster community resident data:\n\n"
                );

        data.append("Resident Count: ")
                .append(residents.size())
                .append("\n\n");

        data.append("Residents:\n");

        for (User resident : residents) {

            data.append("- Name: ")
                    .append(resident.getFullName())
                    .append(", Flat: ")
                    .append(resident.getFlatNumber())
                    .append("\n");
        }

        return data.toString();
    }

    // =========================================================
    // COMMUNITY BILLING
    // =========================================================

    private String getCommunityInvoices(
            Long communityId,
            String timeType,
            Integer month,
            Integer year,
            String requestedInformation
    ) {

        List<Invoice> invoices =
                invoiceRepository
                        .findByBillingCycleCommunityIdOrderByGeneratedAtDesc(
                                communityId
                        );

        if (invoices == null || invoices.isEmpty()) {

            return "No community billing records were found.";
        }

        List<Invoice> filtered =
                filterInvoices(
                        invoices,
                        timeType,
                        month,
                        year
                );

        if (filtered.isEmpty()) {

            return "No matching community billing records were found.";
        }

        StringBuilder data =
                new StringBuilder(
                        "Authorized WaterMaster community billing data:\n\n"
                );

        /*
         * The original semantic request is preserved here.
         *
         * No question text is interpreted using if/contains logic.
         * Groq already understood the user's intention.
         */

        appendRequestedInformation(
                data,
                requestedInformation
        );

        /*
         * =========================================================
         * DATABASE PAYMENT STATUS
         * =========================================================
         *
         * The status comes directly from Invoice.status.
         *
         * Groq does not calculate this.
         */

        data.append("Resident Payment Status:\n");

        int paid = 0;
        int unpaid = 0;
        int partial = 0;
        int unknown = 0;

        for (Invoice invoice : filtered) {

            String residentName =
                    invoice.getUser() != null
                            ? invoice.getUser().getFullName()
                            : "Unknown Resident";

            String status =
                    invoice.getStatus();

            if (status == null || status.isBlank()) {

                status = "UNKNOWN";
            }

            data.append("- ")
                    .append(residentName)
                    .append(" → ")
                    .append(status.toUpperCase())
                    .append("\n");

            if ("PAID".equalsIgnoreCase(status)) {

                paid++;

            } else if ("PARTIAL".equalsIgnoreCase(status)) {

                partial++;

            } else if ("UNPAID".equalsIgnoreCase(status)) {

                unpaid++;

            } else {

                unknown++;
            }
        }

        data.append("\n");

        /*
         * =========================================================
         * BILLING SUMMARY
         * =========================================================
         */

        data.append("Billing Summary:\n");

        data.append("Total Invoices: ")
                .append(filtered.size())
                .append("\n");

        data.append("Paid Invoices: ")
                .append(paid)
                .append("\n");

        data.append("Partial Invoices: ")
                .append(partial)
                .append("\n");

        data.append("Unpaid Invoices: ")
                .append(unpaid)
                .append("\n");

        data.append("Unknown Status Invoices: ")
                .append(unknown)
                .append("\n\n");

        /*
         * =========================================================
         * COMPLETE INVOICE DATA
         * =========================================================
         *
         * Keeping the complete authorized invoice data allows Groq
         * to answer different billing questions without adding a
         * separate Java branch for every question.
         */

        data.append("Invoice Details:\n\n");

        for (Invoice invoice : filtered) {

            appendInvoice(
                    data,
                    invoice
            );
        }

        return data.toString();
    }

    // =========================================================
    // COMMUNITY PAYMENTS
    // =========================================================

    private String getCommunityPayments(
            Long communityId,
            String timeType,
            Integer month,
            Integer year,
            String requestedInformation
    ) {

        List<Payment> payments =
                paymentRepository
                        .findByInvoiceBillingCycleCommunityIdOrderByPaymentDateDesc(
                                communityId
                        );

        if (payments == null || payments.isEmpty()) {

            return "No community payment records were found.";
        }

        List<Payment> filtered =
                filterPayments(
                        payments,
                        timeType,
                        month,
                        year
                );

        if (filtered.isEmpty()) {

            return "No matching community payment records were found.";
        }

        StringBuilder data =
                new StringBuilder(
                        "Authorized WaterMaster community payment data:\n\n"
                );

        appendRequestedInformation(
                data,
                requestedInformation
        );

        for (Payment payment : filtered) {

            appendPayment(
                    data,
                    payment
            );
        }

        return data.toString();
    }

    // =========================================================
    // COMMUNITY USAGE
    // =========================================================

    private String getCommunityUsage(
            Long communityId,
            String timeType,
            Integer month,
            Integer year,
            String requestedInformation
    ) {

        List<MeterReading> readings =
                getCommunityMeterReadings(communityId);

        if (readings.isEmpty()) {

            return "No community water usage records were found.";
        }

        double totalUsage = 0.0;

        StringBuilder data =
                new StringBuilder(
                        "Authorized WaterMaster community water usage data:\n\n"
                );

        appendRequestedInformation(
                data,
                requestedInformation
        );

        boolean found = false;

        for (MeterReading reading : readings) {

            if (!matchesPeriod(
                    reading.getReadingDate(),
                    timeType,
                    month,
                    year
            )) {

                continue;
            }

            found = true;

            totalUsage +=
                    reading.getMonthlyUsage() != null
                            ? reading.getMonthlyUsage()
                            : 0.0;

            data.append("Resident: ")
                    .append(
                            reading.getResident() != null
                                    ? reading.getResident().getFullName()
                                    : "-"
                    )
                    .append("\n");

            data.append("Flat: ")
                    .append(reading.getFlatNumber())
                    .append("\n");

            data.append("Reading Date: ")
                    .append(reading.getReadingDate())
                    .append("\n");

            data.append("Current Reading: ")
                    .append(reading.getCurrentReading())
                    .append(" KL\n");

            data.append("Monthly Usage: ")
                    .append(reading.getMonthlyUsage())
                    .append(" KL\n\n");
        }

        if (!found) {

            return "No community water usage records were found for the requested period.";
        }

        data.append("Total Usage in Selected Period: ")
                .append(totalUsage)
                .append(" KL\n");

        return data.toString();
    }

    // =========================================================
    // COMMUNITY METER READINGS
    // =========================================================

    private List<MeterReading> getCommunityMeterReadings(
            Long communityId
    ) {

        return meterReadingRepository
                .findByResidentCommunityIdOrderByReadingDateDesc(
                        communityId
                );
    }

    // =========================================================
    // TARIFF PLANS
    // =========================================================

    private String getTariffs(Long communityId) {

        List<TariffPlan> plans =
                tariffPlanRepository
                        .findByCommunityIdOrderByCreatedAtDesc(
                                communityId
                        );

        if (plans == null || plans.isEmpty()) {

            return "No tariff plans were found.";
        }

        StringBuilder data =
                new StringBuilder(
                        "Authorized WaterMaster community tariff data:\n\n"
                );

        for (TariffPlan plan : plans) {

            data.append("Plan Name: ")
                    .append(plan.getPlanName())
                    .append("\n");

            data.append("Description: ")
                    .append(plan.getDescription())
                    .append("\n");

            data.append("Active: ")
                    .append(plan.getActive())
                    .append("\n");

            List<TariffTier> tiers =
                    tariffTierRepository
                            .findByTariffPlanIdOrderByTierNumberAsc(
                                    plan.getId()
                            );

            for (TariffTier tier : tiers) {

                data.append("Tier ")
                        .append(tier.getTierNumber())
                        .append(": ")
                        .append(tier.getFromKl())
                        .append(" - ")
                        .append(tier.getToKl())
                        .append(" KL, Rate ₹")
                        .append(tier.getRatePerKl())
                        .append(" per KL\n");
            }

            data.append("\n");
        }

        return data.toString();
    }

    // =========================================================
    // BULK WATER PURCHASES
    // =========================================================

    private String getBulkPurchases(
            Long communityId,
            String timeType,
            Integer month,
            Integer year
    ) {

        List<BulkWaterPurchase> purchases =
                bulkWaterPurchaseRepository
                        .findByCommunityIdOrderByPurchaseDateDesc(
                                communityId
                        );

        if (purchases == null || purchases.isEmpty()) {

            return "No bulk water purchase records were found.";
        }

        StringBuilder data =
                new StringBuilder(
                        "Authorized WaterMaster bulk water purchase data:\n\n"
                );

        boolean found = false;

        for (BulkWaterPurchase purchase : purchases) {

            if (!matchesPeriod(
                    purchase.getPurchaseDate(),
                    timeType,
                    month,
                    year
            )) {

                continue;
            }

            found = true;

            data.append("Purchase Type: ")
                    .append(purchase.getPurchaseType())
                    .append("\n");

            data.append("Purchase Date: ")
                    .append(purchase.getPurchaseDate())
                    .append("\n");

            data.append("Volume: ")
                    .append(purchase.getVolumeLiters())
                    .append(" liters\n");

            data.append("Unit Cost: ₹")
                    .append(purchase.getUnitCost())
                    .append("\n");

            data.append("Total Cost: ₹")
                    .append(purchase.getTotalCost())
                    .append("\n");

            data.append("Supplier: ")
                    .append(purchase.getSupplierName())
                    .append("\n");

            data.append("Reference: ")
                    .append(purchase.getReferenceNumber())
                    .append("\n\n");
        }

        if (!found) {

            return "No bulk water purchase was found for the requested period.";
        }

        return data.toString();
    }

    // =========================================================
    // BILLING CYCLES
    // =========================================================

    private String getBillingCycles(Long communityId) {

        List<BillingCycle> cycles =
                billingCycleRepository
                        .findByCommunityIdOrderByStartDateDesc(
                                communityId
                        );

        if (cycles == null || cycles.isEmpty()) {

            return "No billing cycles were found.";
        }

        StringBuilder data =
                new StringBuilder(
                        "Authorized WaterMaster billing cycle data:\n\n"
                );

        for (BillingCycle cycle : cycles) {

            data.append("Cycle: ")
                    .append(cycle.getCycleName())
                    .append("\n");

            data.append("Start Date: ")
                    .append(cycle.getStartDate())
                    .append("\n");

            data.append("End Date: ")
                    .append(cycle.getEndDate())
                    .append("\n");

            data.append("Due Date: ")
                    .append(cycle.getDueDate())
                    .append("\n");

            data.append("Status: ")
                    .append(cycle.getStatus())
                    .append("\n\n");
        }

        return data.toString();
    }

    // =========================================================
    // COMMUNITY NOTIFICATIONS
    // =========================================================

    private String getCommunityNotifications(
            Long communityId
    ) {

        List<Notification> notifications =
                notificationRepository
                        .findByCommunityIdOrderByCreatedAtDesc(
                                communityId
                        );

        if (notifications == null
                || notifications.isEmpty()) {

            return "No community notifications were found.";
        }

        StringBuilder data =
                new StringBuilder(
                        "Authorized WaterMaster community notifications:\n\n"
                );

        for (Notification notification : notifications) {

            data.append("Title: ")
                    .append(notification.getTitle())
                    .append("\n");

            data.append("Message: ")
                    .append(notification.getMessage())
                    .append("\n");

            data.append("Severity: ")
                    .append(notification.getSeverity())
                    .append("\n");

            data.append("Created At: ")
                    .append(notification.getCreatedAt())
                    .append("\n\n");
        }

        return data.toString();
    }

    // =========================================================
    // COST DISTRIBUTIONS
    // =========================================================

    private String getCostDistributions(
            Long communityId
    ) {

        List<CostDistribution> distributions =
                costDistributionRepository
                        .findByBillingCycleCommunityIdOrderByAllocatedCostDesc(
                                communityId
                        );

        if (distributions == null
                || distributions.isEmpty()) {

            return "No cost distribution records were found.";
        }

        StringBuilder data =
                new StringBuilder(
                        "Authorized WaterMaster cost distribution data:\n\n"
                );

        for (CostDistribution distribution : distributions) {

            data.append("Resident: ")
                    .append(
                            distribution.getUser() != null
                                    ? distribution.getUser().getFullName()
                                    : "-"
                    )
                    .append("\n");

            data.append("Consumption: ")
                    .append(distribution.getConsumptionKl())
                    .append(" KL\n");

            data.append("Distribution Method: ")
                    .append(distribution.getDistributionMethod())
                    .append("\n");

            data.append("Area: ")
                    .append(distribution.getAreaSqft())
                    .append("\n");

            data.append("Allocated Cost: ₹")
                    .append(distribution.getAllocatedCost())
                    .append("\n\n");
        }

        return data.toString();
    }

    // =========================================================
    // ALERT SETTINGS
    // =========================================================

    private String getAlertSettings(
            Long communityId
    ) {

        return alertSettingRepository
                .findByCommunityId(communityId)
                .map(setting -> """
                        Authorized WaterMaster alert settings:

                        Usage Threshold: %s KL
                        Leakage Detection Enabled: %s
                        Threshold Alert Enabled: %s
                        Email Alert Enabled: %s
                        Created At: %s
                        """.formatted(
                        setting.getUsageThresholdKl(),
                        setting.getLeakageDetectionEnabled(),
                        setting.getThresholdAlertEnabled(),
                        setting.getEmailAlertEnabled(),
                        setting.getCreatedAt()
                ))
                .orElse(
                        "No alert settings were found."
                );
    }

    // =========================================================
    // PAYMENT DELAY SLABS
    // =========================================================

    private String getPaymentDelaySlabs(
            Long communityId
    ) {

        List<PaymentDelaySlab> slabs =
                paymentDelaySlabRepository
                        .findByCommunityIdOrderByDelayDaysAsc(
                                communityId
                        );

        if (slabs == null || slabs.isEmpty()) {

            return "No payment delay slabs were found.";
        }

        StringBuilder data =
                new StringBuilder(
                        "Authorized WaterMaster payment delay data:\n\n"
                );

        for (PaymentDelaySlab slab : slabs) {

            data.append("Delay Days: ")
                    .append(slab.getDelayDays())
                    .append("\n");

            data.append("Surcharge: ₹")
                    .append(slab.getSurcharge())
                    .append("\n\n");
        }

        return data.toString();
    }

    // =========================================================
    // INVOICE FILTERING
    // =========================================================

    private List<Invoice> filterInvoices(
            List<Invoice> invoices,
            String timeType,
            Integer month,
            Integer year
    ) {

        if (timeType == null
                || "NONE".equalsIgnoreCase(timeType)
                || "HISTORY".equalsIgnoreCase(timeType)) {

            return invoices;
        }

        return invoices.stream()
                .filter(invoice -> {

                    if (invoice.getBillingCycle() == null
                            || invoice.getBillingCycle().getStartDate() == null) {

                        return false;
                    }

                    LocalDate date =
                            invoice.getBillingCycle()
                                    .getStartDate();

                    return matchesPeriod(
                            date,
                            timeType,
                            month,
                            year
                    );
                })
                .toList();
    }

    // =========================================================
    // PAYMENT FILTERING
    // =========================================================

    private List<Payment> filterPayments(
            List<Payment> payments,
            String timeType,
            Integer month,
            Integer year
    ) {

        if (timeType == null
                || "NONE".equalsIgnoreCase(timeType)
                || "HISTORY".equalsIgnoreCase(timeType)) {

            return payments;
        }

        return payments.stream()
                .filter(payment ->
                        payment.getPaymentDate() != null
                                && matchesPeriod(
                                payment.getPaymentDate().toLocalDate(),
                                timeType,
                                month,
                                year
                        )
                )
                .toList();
    }

    // =========================================================
    // PERIOD MATCHING
    // =========================================================

    private boolean matchesPeriod(
            LocalDate date,
            String timeType,
            Integer month,
            Integer year
    ) {

        if (date == null) {
            return false;
        }

        if (timeType == null
                || "NONE".equalsIgnoreCase(timeType)
                || "HISTORY".equalsIgnoreCase(timeType)) {

            return true;
        }

        if ("CURRENT".equalsIgnoreCase(timeType)) {

            YearMonth current =
                    YearMonth.now();

            return YearMonth.from(date)
                    .equals(current);
        }

        if ("LAST_MONTH".equalsIgnoreCase(timeType)) {

            YearMonth last =
                    YearMonth.now().minusMonths(1);

            return YearMonth.from(date)
                    .equals(last);
        }

        if ("MONTH".equalsIgnoreCase(timeType)
                && month != null) {

            int selectedYear =
                    year != null
                            ? year
                            : LocalDate.now().getYear();

            return date.getMonthValue() == month
                    && date.getYear() == selectedYear;
        }

        return true;
    }

    // =========================================================
    // APPEND INVOICE
    // =========================================================

    private void appendInvoice(
            StringBuilder data,
            Invoice invoice
    ) {

        data.append("Invoice Number: ")
                .append(invoice.getInvoiceNumber())
                .append("\n");

        data.append("Resident: ")
                .append(
                        invoice.getUser() != null
                                ? invoice.getUser().getFullName()
                                : "-"
                )
                .append("\n");

        data.append("Flat: ")
                .append(invoice.getFlatNumber())
                .append("\n");

        data.append("Consumption: ")
                .append(invoice.getConsumptionKl())
                .append(" KL\n");

        data.append("Water Charge: ₹")
                .append(invoice.getWaterCharge())
                .append("\n");

        data.append("Shared Area Charge: ₹")
                .append(invoice.getSharedAreaCharge())
                .append("\n");

        data.append("Adjustment: ₹")
                .append(invoice.getAdjustment())
                .append("\n");

        data.append("Total Amount: ₹")
                .append(invoice.getTotalAmount())
                .append("\n");

        data.append("Status: ")
                .append(invoice.getStatus())
                .append("\n");

        data.append("Due Date: ")
                .append(invoice.getDueDate())
                .append("\n");

        data.append("Generated At: ")
                .append(invoice.getGeneratedAt())
                .append("\n");

        data.append("Paid At: ")
                .append(invoice.getPaidAt())
                .append("\n\n");
    }

    // =========================================================
    // APPEND PAYMENT
    // =========================================================

    private void appendPayment(
            StringBuilder data,
            Payment payment
    ) {

        data.append("Payment ID: ")
                .append(payment.getId())
                .append("\n");

        if (payment.getInvoice() != null) {

            data.append("Invoice Number: ")
                    .append(
                            payment.getInvoice()
                                    .getInvoiceNumber()
                    )
                    .append("\n");

            data.append("Flat: ")
                    .append(
                            payment.getInvoice()
                                    .getFlatNumber()
                    )
                    .append("\n");
        }

        data.append("Amount Paid: ₹")
                .append(payment.getAmount())
                .append("\n");

        data.append("Payment Date: ")
                .append(payment.getPaymentDate())
                .append("\n");

        data.append("Payment Method: ")
                .append(payment.getPaymentMethod())
                .append("\n");

        data.append("Reference Number: ")
                .append(payment.getReferenceNumber())
                .append("\n\n");
    }

    // =========================================================
    // REQUESTED INFORMATION
    // =========================================================
    //
    // This method DOES NOT interpret the request.
    //
    // Groq already converts the natural-language question into
    // requestedInformation.
    //
    // We simply preserve it as context for the final AI response.
    //
    // Therefore:
    //
    // NO:
    // if(question.contains("unpaid"))
    // if(question.contains("paid"))
    // if(question.contains("amount"))
    //
    // etc.
    //
    // =========================================================

    private void appendRequestedInformation(
            StringBuilder data,
            String requestedInformation
    ) {

        if (requestedInformation == null
                || requestedInformation.isBlank()) {

            return;
        }

        data.append("Requested Information Context: ")
                .append(requestedInformation.trim())
                .append("\n\n");
    }

    // =========================================================
    // NORMALIZE DOMAIN
    // =========================================================

    private String normalize(
            String domain,
            String entity,
            String action
    ) {

        if (domain != null && !domain.isBlank()) {

            return domain
                    .trim()
                    .toUpperCase()
                    .replace("-", "_")
                    .replace(" ", "_");
        }

        if (entity != null && !entity.isBlank()) {

            return entity
                    .trim()
                    .toUpperCase()
                    .replace("-", "_")
                    .replace(" ", "_");
        }

        return action != null
                ? action
                .trim()
                .toUpperCase()
                .replace("-", "_")
                .replace(" ", "_")
                : "";
    }

    // =========================================================
    // CHECK MULTIPLE VALUES
    // =========================================================

    private boolean isAny(
            String value,
            String... options
    ) {

        for (String option : options) {

            if (option.equalsIgnoreCase(value)) {
                return true;
            }
        }

        return false;
    }

    // =========================================================
    // EXTRACT STRING FROM GROQ JSON
    // =========================================================

    private String extractString(
            String json,
            String key
    ) {

        if (json == null
                || json.isBlank()
                || key == null
                || key.isBlank()) {

            return null;
        }

        String pattern =
                "\"" + key + "\"";

        int keyIndex =
                json.indexOf(pattern);

        if (keyIndex < 0) {
            return null;
        }

        int colon =
                json.indexOf(
                        ":",
                        keyIndex + pattern.length()
                );

        if (colon < 0) {
            return null;
        }

        String remaining =
                json.substring(colon + 1).trim();

        /*
         * IMPORTANT:
         *
         * If Groq returned:
         *
         * "communityName":null
         *
         * return null.
         *
         * Do NOT accidentally read the next JSON key.
         */

        if (remaining.startsWith("null")) {
            return null;
        }

        /*
         * String value
         */

        if (!remaining.startsWith("\"")) {
            return null;
        }

        int firstQuote = 0;

        int secondQuote = -1;

        boolean escaped = false;

        for (int i = firstQuote + 1;
             i < remaining.length();
             i++) {

            char c = remaining.charAt(i);

            if (escaped) {
                escaped = false;
                continue;
            }

            if (c == '\\') {
                escaped = true;
                continue;
            }

            if (c == '"') {
                secondQuote = i;
                break;
            }
        }

        if (secondQuote < 0) {
            return null;
        }

        return remaining.substring(
                firstQuote + 1,
                secondQuote
        );
    }

    // =========================================================
    // EXTRACT INTEGER FROM GROQ JSON
    // =========================================================

    private Integer extractInteger(
            String json,
            String key
    ) {

        String pattern =
                "\"" + key + "\"";

        int keyIndex =
                json.indexOf(pattern);

        if (keyIndex < 0) {
            return null;
        }

        int colon =
                json.indexOf(
                        ":",
                        keyIndex
                );

        if (colon < 0) {
            return null;
        }

        String remaining =
                json.substring(colon + 1)
                        .trim();

        if (remaining.startsWith("null")) {
            return null;
        }

        StringBuilder number =
                new StringBuilder();

        for (int i = 0;
             i < remaining.length();
             i++) {

            char c =
                    remaining.charAt(i);

            if (Character.isDigit(c)
                    || c == '-') {

                number.append(c);

            } else if (!number.isEmpty()) {

                break;
            }
        }

        if (number.isEmpty()) {
            return null;
        }

        try {

            return Integer.parseInt(
                    number.toString()
            );

        } catch (NumberFormatException e) {

            return null;
        }
    }

    // =========================================================
    // NORMALIZE COMMUNITY NAME
    // =========================================================

    private String normalizeCommunityName(
            String communityName
    ) {

        if (communityName == null) {
            return "";
        }

        return communityName
                .trim()
                .replaceAll("\\s+", " ")
                .toLowerCase();
    }
}