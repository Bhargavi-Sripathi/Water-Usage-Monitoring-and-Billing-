package com.wm.wm.service;

import com.wm.wm.dto.AdminReportsResponse;
import com.wm.wm.dto.AdminReportsResponse.BillingSummary;
import com.wm.wm.dto.AdminReportsResponse.CommunitySummary;
import com.wm.wm.dto.AdminReportsResponse.HouseholdComparison;
import com.wm.wm.dto.AdminReportsResponse.MonthlyConsumption;
import com.wm.wm.dto.AdminReportsResponse.ReportPeriod;
import com.wm.wm.dto.AdminReportsResponse.ReportSummary;
import com.wm.wm.dto.AdminReportsResponse.WaterBalance;
import com.wm.wm.entity.BillingCycle;
import com.wm.wm.entity.BulkWaterPurchase;
import com.wm.wm.entity.Invoice;
import com.wm.wm.entity.MeterReading;
import com.wm.wm.entity.Payment;
import com.wm.wm.entity.User;
import com.wm.wm.repository.BillingCycleRepository;
import com.wm.wm.repository.BulkWaterPurchaseRepository;
import com.wm.wm.repository.InvoiceRepository;
import com.wm.wm.repository.MeterReadingRepository;
import com.wm.wm.repository.PaymentRepository;
import com.wm.wm.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Service
public class AdminReportsService {

    private final AuthenticationService authenticationService;
    private final UserRepository userRepository;
    private final MeterReadingRepository meterReadingRepository;
    private final InvoiceRepository invoiceRepository;
    private final PaymentRepository paymentRepository;
    private final BillingCycleRepository billingCycleRepository;
    private final BulkWaterPurchaseRepository bulkWaterPurchaseRepository;

    private static final DateTimeFormatter MONTH_FORMAT =
            DateTimeFormatter.ofPattern("MMM yyyy");

    public AdminReportsService(
            AuthenticationService authenticationService,
            UserRepository userRepository,
            MeterReadingRepository meterReadingRepository,
            InvoiceRepository invoiceRepository,
            PaymentRepository paymentRepository,
            BillingCycleRepository billingCycleRepository,
            BulkWaterPurchaseRepository bulkWaterPurchaseRepository
    ) {
        this.authenticationService = authenticationService;
        this.userRepository = userRepository;
        this.meterReadingRepository = meterReadingRepository;
        this.invoiceRepository = invoiceRepository;
        this.paymentRepository = paymentRepository;
        this.billingCycleRepository = billingCycleRepository;
        this.bulkWaterPurchaseRepository = bulkWaterPurchaseRepository;
    }

    @Transactional(readOnly = true)
    public AdminReportsResponse getAdminReports() {

        User currentUser = authenticationService.getCurrentUser();

        String role = currentUser.getRole();

        if (!"COMMUNITY_ADMIN".equalsIgnoreCase(role)
                && !"ADMIN".equalsIgnoreCase(role)) {
            throw new RuntimeException(
                    "Only community administrators can access reports"
            );
        }

        Long communityId = authenticationService.getCurrentCommunityId();

        if (communityId == null) {
            throw new RuntimeException(
                    "Community is not associated with the authenticated user"
            );
        }

        if (currentUser.getCommunity() == null) {
            throw new RuntimeException(
                    "Community information is not available"
            );
        }

        Long actualCommunityId = currentUser.getCommunity().getId();

        if (!Objects.equals(communityId, actualCommunityId)) {
            throw new RuntimeException(
                    "Invalid community access"
            );
        }

        List<User> residents =
                userRepository.findByCommunityIdAndRole(
                        communityId,
                        "RESIDENT"
                );

        List<MeterReading> meterReadings =
                meterReadingRepository
                        .findByResidentCommunityIdOrderByReadingDateDesc(
                                communityId
                        );

        List<Invoice> invoices =
                invoiceRepository
                        .findByBillingCycleCommunityIdOrderByGeneratedAtDesc(
                                communityId
                        );

        List<Payment> payments =
                paymentRepository
                        .findByInvoiceBillingCycleCommunityIdOrderByPaymentDateDesc(
                                communityId
                        );

        List<BillingCycle> billingCycles =
                billingCycleRepository
                        .findByCommunityIdOrderByStartDateDesc(
                                communityId
                        );

        List<BulkWaterPurchase> bulkPurchases =
                bulkWaterPurchaseRepository
                        .findByCommunityIdOrderByPurchaseDateDesc(
                                communityId
                        );

        AdminReportsResponse response =
                new AdminReportsResponse();

        response.setCommunity(
                new CommunitySummary(
                        currentUser.getCommunity().getId(),
                        currentUser.getCommunity().getCommunityName()
                )
        );

        response.setSummary(
                buildOverallSummary(
                        residents,
                        meterReadings,
                        invoices,
                        payments
                )
        );

        response.setPeriods(
                buildPeriods(billingCycles)
        );

        response.setMonthlyConsumption(
                buildMonthlyConsumption(meterReadings)
        );

        response.setBillingSummary(
                buildBillingSummary(
                        billingCycles,
                        invoices,
                        payments
                )
        );

        response.setHouseholdComparison(
                buildHouseholdComparison(invoices)
        );

        response.setWaterBalance(
                buildWaterBalance(
                        meterReadings,
                        bulkPurchases
                )
        );

        return response;
    }


    // ---------------------------------------------------------
    // Overall Summary
    // ---------------------------------------------------------

    private ReportSummary buildOverallSummary(
            List<User> residents,
            List<MeterReading> meterReadings,
            List<Invoice> invoices,
            List<Payment> payments
    ) {

        BigDecimal totalConsumption =
                meterReadings.stream()
                        .map(MeterReading::getMonthlyUsage)
                        .filter(Objects::nonNull)
                        .map(this::toBigDecimal)
                        .reduce(
                                BigDecimal.ZERO,
                                BigDecimal::add
                        );

        BigDecimal totalBilled =
                invoices.stream()
                        .map(Invoice::getTotalAmount)
                        .filter(Objects::nonNull)
                        .reduce(
                                BigDecimal.ZERO,
                                BigDecimal::add
                        );

        BigDecimal totalCollected =
                payments.stream()
                        .map(Payment::getAmount)
                        .filter(Objects::nonNull)
                        .reduce(
                                BigDecimal.ZERO,
                                BigDecimal::add
                        );

        BigDecimal outstanding =
                totalBilled
                        .subtract(totalCollected)
                        .max(BigDecimal.ZERO);

        BigDecimal collectionRate =
                BigDecimal.ZERO;

        if (totalBilled.compareTo(BigDecimal.ZERO) > 0) {
            collectionRate =
                    totalCollected
                            .multiply(BigDecimal.valueOf(100))
                            .divide(
                                    totalBilled,
                                    2,
                                    RoundingMode.HALF_UP
                            );
        }

        return new ReportSummary(
                residents.size(),
                scale(totalConsumption),
                scale(totalBilled),
                scale(totalCollected),
                scale(outstanding),
                collectionRate
        );
    }


    // ---------------------------------------------------------
    // Billing Periods
    // ---------------------------------------------------------

    private List<ReportPeriod> buildPeriods(
            List<BillingCycle> billingCycles
    ) {

        List<ReportPeriod> result =
                new ArrayList<>();

        for (BillingCycle cycle : billingCycles) {

            result.add(
                    new ReportPeriod(
                            cycle.getId(),
                            cycle.getCycleName(),
                            cycle.getStartDate(),
                            cycle.getEndDate(),
                            cycle.getDueDate()
                    )
            );
        }

        return result;
    }


    // ---------------------------------------------------------
    // Monthly Consumption
    // ---------------------------------------------------------

    private List<MonthlyConsumption> buildMonthlyConsumption(
            List<MeterReading> meterReadings
    ) {

        Map<String, BigDecimal> monthlyTotals =
                new LinkedHashMap<>();

        List<MeterReading> sortedReadings =
                new ArrayList<>(meterReadings);

        sortedReadings.sort(
                Comparator.comparing(
                        MeterReading::getReadingDate,
                        Comparator.nullsLast(Comparator.naturalOrder())
                )
        );

        for (MeterReading reading : sortedReadings) {

            if (reading.getReadingDate() == null
                    || reading.getMonthlyUsage() == null) {
                continue;
            }

            String month =
                    reading.getReadingDate()
                            .withDayOfMonth(1)
                            .format(MONTH_FORMAT);

            BigDecimal usage =
                    toBigDecimal(
                            reading.getMonthlyUsage()
                    );

            monthlyTotals.merge(
                    month,
                    usage,
                    BigDecimal::add
            );
        }

        List<MonthlyConsumption> result =
                new ArrayList<>();

        for (Map.Entry<String, BigDecimal> entry
                : monthlyTotals.entrySet()) {

            result.add(
                    new MonthlyConsumption(
                            entry.getKey(),
                            scale(entry.getValue())
                    )
            );
        }

        return result;
    }


    // ---------------------------------------------------------
    // Billing Summary
    // ---------------------------------------------------------

    private List<BillingSummary> buildBillingSummary(
            List<BillingCycle> billingCycles,
            List<Invoice> invoices,
            List<Payment> payments
    ) {

        Map<Long, List<Invoice>> invoicesByCycle =
                new LinkedHashMap<>();

        for (Invoice invoice : invoices) {

            if (invoice.getBillingCycle() == null
                    || invoice.getBillingCycle().getId() == null) {
                continue;
            }

            Long cycleId =
                    invoice.getBillingCycle().getId();

            invoicesByCycle
                    .computeIfAbsent(
                            cycleId,
                            key -> new ArrayList<>()
                    )
                    .add(invoice);
        }

        Map<Long, BigDecimal> paymentsByCycle =
                new LinkedHashMap<>();

        for (Payment payment : payments) {

            if (payment.getInvoice() == null
                    || payment.getInvoice().getBillingCycle() == null
                    || payment.getInvoice().getBillingCycle().getId() == null
                    || payment.getAmount() == null) {
                continue;
            }

            Long cycleId =
                    payment.getInvoice()
                            .getBillingCycle()
                            .getId();

            paymentsByCycle.merge(
                    cycleId,
                    payment.getAmount(),
                    BigDecimal::add
            );
        }

        List<BillingCycle> sortedCycles =
                new ArrayList<>(billingCycles);

        sortedCycles.sort(
                Comparator.comparing(
                        BillingCycle::getStartDate,
                        Comparator.nullsLast(Comparator.naturalOrder())
                )
        );

        List<BillingSummary> result =
                new ArrayList<>();

        for (BillingCycle cycle : sortedCycles) {

            List<Invoice> cycleInvoices =
                    invoicesByCycle.getOrDefault(
                            cycle.getId(),
                            Collections.emptyList()
                    );

            BigDecimal billed =
                    cycleInvoices.stream()
                            .map(Invoice::getTotalAmount)
                            .filter(Objects::nonNull)
                            .reduce(
                                    BigDecimal.ZERO,
                                    BigDecimal::add
                            );

            BigDecimal collected =
                    paymentsByCycle.getOrDefault(
                            cycle.getId(),
                            BigDecimal.ZERO
                    );

            BigDecimal outstanding =
                    billed
                            .subtract(collected)
                            .max(BigDecimal.ZERO);

            long paidCount =
                    cycleInvoices.stream()
                            .filter(this::isInvoicePaid)
                            .count();

            long unpaidCount =
                    cycleInvoices.size() - paidCount;

            result.add(
                    new BillingSummary(
                            cycle.getId(),
                            cycle.getCycleName(),
                            scale(billed),
                            scale(collected),
                            scale(outstanding),
                            cycleInvoices.size(),
                            paidCount,
                            unpaidCount
                    )
            );
        }

        return result;
    }


    // ---------------------------------------------------------
    // Household Comparison
    // ---------------------------------------------------------

    private List<HouseholdComparison> buildHouseholdComparison(
            List<Invoice> invoices
    ) {

        List<HouseholdComparison> result =
                new ArrayList<>();

        for (Invoice invoice : invoices) {

            if (invoice.getBillingCycle() == null
                    || invoice.getBillingCycle().getId() == null
                    || invoice.getUser() == null) {
                continue;
            }

            BigDecimal consumption =
                    invoice.getConsumptionKl();

            if (consumption == null) {
                consumption = BigDecimal.ZERO;
            }

            User resident =
                    invoice.getUser();

            result.add(
                    new HouseholdComparison(
                            invoice.getBillingCycle().getId(),
                            invoice.getBillingCycle().getCycleName(),
                            resident.getId(),
                            resident.getFullName(),
                            invoice.getFlatNumber() != null
                                    ? invoice.getFlatNumber()
                                    : resident.getFlatNumber(),
                            scale(consumption)
                    )
            );
        }

        result.sort(
                Comparator
                        .comparing(
                                HouseholdComparison::getPeriod,
                                Comparator.nullsLast(
                                        Comparator.naturalOrder()
                                )
                        )
                        .thenComparing(
                                HouseholdComparison::getFlatNumber,
                                Comparator.nullsLast(
                                        Comparator.naturalOrder()
                                )
                        )
        );

        return result;
    }


    // ---------------------------------------------------------
    // Water Balance
    // ---------------------------------------------------------

    private List<WaterBalance> buildWaterBalance(
            List<MeterReading> meterReadings,
            List<BulkWaterPurchase> bulkPurchases
    ) {

        Map<String, BigDecimal> consumptionByMonth =
                new LinkedHashMap<>();

        for (MeterReading reading : meterReadings) {

            if (reading.getReadingDate() == null
                    || reading.getMonthlyUsage() == null) {
                continue;
            }

            String month =
                    reading.getReadingDate()
                            .withDayOfMonth(1)
                            .format(MONTH_FORMAT);

            BigDecimal usage =
                    toBigDecimal(
                            reading.getMonthlyUsage()
                    );

            consumptionByMonth.merge(
                    month,
                    usage,
                    BigDecimal::add
            );
        }

        Map<String, BigDecimal> purchaseByMonth =
                new LinkedHashMap<>();

        for (BulkWaterPurchase purchase : bulkPurchases) {

            if (purchase.getPurchaseDate() == null
                    || purchase.getVolumeLiters() == null) {
                continue;
            }

            String month =
                    purchase.getPurchaseDate()
                            .withDayOfMonth(1)
                            .format(MONTH_FORMAT);

            BigDecimal purchasedKl =
                    purchase.getVolumeLiters()
                            .divide(
                                    BigDecimal.valueOf(1000),
                                    3,
                                    RoundingMode.HALF_UP
                            );

            purchaseByMonth.merge(
                    month,
                    purchasedKl,
                    BigDecimal::add
            );
        }

        List<String> months =
                new ArrayList<>();

        months.addAll(consumptionByMonth.keySet());

        for (String month : purchaseByMonth.keySet()) {
            if (!months.contains(month)) {
                months.add(month);
            }
        }

        months.sort(
                Comparator.naturalOrder()
        );

        List<WaterBalance> result =
                new ArrayList<>();

        for (String month : months) {

            BigDecimal purchased =
                    purchaseByMonth.getOrDefault(
                            month,
                            BigDecimal.ZERO
                    );

            BigDecimal consumed =
                    consumptionByMonth.getOrDefault(
                            month,
                            BigDecimal.ZERO
                    );

            BigDecimal difference =
                    purchased.subtract(consumed);

            result.add(
                    new WaterBalance(
                            month,
                            scale(purchased),
                            scale(consumed),
                            scale(difference)
                    )
            );
        }

        return result;
    }


    // ---------------------------------------------------------
    // Helpers
    // ---------------------------------------------------------

    private boolean isInvoicePaid(Invoice invoice) {

        if (invoice.getStatus() == null) {
            return false;
        }

        return "PAID".equalsIgnoreCase(invoice.getStatus())
                || "SETTLED".equalsIgnoreCase(invoice.getStatus());
    }

    private BigDecimal toBigDecimal(Double value) {

        if (value == null) {
            return BigDecimal.ZERO;
        }

        return BigDecimal.valueOf(value);
    }

    private BigDecimal scale(BigDecimal value) {

        if (value == null) {
            return BigDecimal.ZERO.setScale(
                    2,
                    RoundingMode.HALF_UP
            );
        }

        return value.setScale(
                2,
                RoundingMode.HALF_UP
        );
    }
}