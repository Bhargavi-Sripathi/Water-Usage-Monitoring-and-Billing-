package com.wm.wm.service;

import com.wm.wm.dto.ResidentReportsResponse;
import com.wm.wm.entity.Invoice;
import com.wm.wm.entity.MeterReading;
import com.wm.wm.entity.Payment;
import com.wm.wm.entity.User;
import com.wm.wm.repository.InvoiceRepository;
import com.wm.wm.repository.MeterReadingRepository;
import com.wm.wm.repository.PaymentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


import com.wm.wm.service.ResidentBillPdfService;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
public class ResidentReportsService {

    private final MeterReadingRepository meterReadingRepository;
    private final InvoiceRepository invoiceRepository;
    private final PaymentRepository paymentRepository;
    private final AuthenticationService authenticationService;
    private final ResidentBillPdfService residentBillPdfService;
    public ResidentReportsService(
            MeterReadingRepository meterReadingRepository,
            InvoiceRepository invoiceRepository,
            PaymentRepository paymentRepository,
            AuthenticationService authenticationService,
            ResidentBillPdfService residentBillPdfService
    ) {
        this.meterReadingRepository =
                meterReadingRepository;

        this.invoiceRepository =
                invoiceRepository;

        this.paymentRepository =
                paymentRepository;

        this.authenticationService =
                authenticationService;

        this.residentBillPdfService =
                residentBillPdfService;
    }

    // =========================================================
    // MAIN REPORT
    // =========================================================

    @Transactional(readOnly = true)
    public ResidentReportsResponse getMyReports() {

        User currentUser =
                authenticationService.getCurrentUser();

        if (!"RESIDENT".equalsIgnoreCase(
                currentUser.getRole()
        )) {

            throw new RuntimeException(
                    "Only residents can access reports"
            );
        }

        Long residentId =
                currentUser.getId();

        Long communityId =
                currentUser.getCommunity() == null
                        ? null
                        : currentUser
                        .getCommunity()
                        .getId();

        if (communityId == null) {

            throw new RuntimeException(
                    "Resident is not assigned to a community"
            );
        }

        // -----------------------------------------------------
        // RESIDENT READINGS
        // -----------------------------------------------------

        List<MeterReading> residentReadings =
                meterReadingRepository
                        .findByResidentIdOrderByReadingDateDescIdDesc(
                                residentId
                        );

        // -----------------------------------------------------
        // COMMUNITY READINGS
        // -----------------------------------------------------

        List<MeterReading> communityReadings =
                meterReadingRepository
                        .findByResidentCommunityIdOrderByReadingDateDesc(
                                communityId
                        );

        // -----------------------------------------------------
        // INVOICES
        // -----------------------------------------------------

        List<Invoice> invoices =
                invoiceRepository
                        .findByUserIdOrderByGeneratedAtDesc(
                                residentId
                        );

        // -----------------------------------------------------
        // SUMMARY
        // -----------------------------------------------------

        BigDecimal totalConsumption =
                calculateTotalConsumption(
                        residentReadings
                );

        BigDecimal monthlyAverage =
                calculateMonthlyAverage(
                        residentReadings
                );

        BigDecimal communityAverage =
                calculateCommunityAverage(
                        communityReadings
                );



        BigDecimal residentAverage =
                monthlyAverage;

        BigDecimal efficiency =
                calculateEfficiency(
                        residentAverage,
                        communityAverage
                );

        BigDecimal conservationScore =
                calculateConservationScore(
                        residentAverage,
                        communityAverage
                );

        BigDecimal outstandingDues =
                calculateOutstandingDues(
                        invoices
                );

        // -----------------------------------------------------
        // RESPONSE
        // -----------------------------------------------------

        ResidentReportsResponse response =
                new ResidentReportsResponse();

        response.setTotalConsumption(
                totalConsumption
        );

        response.setMonthlyAverage(
                monthlyAverage
        );

        response.setEfficiency(
                efficiency
        );

        response.setOutstandingDues(
                outstandingDues
        );

        response.setConservationScore(
                conservationScore
        );



        response.setBenchmark(
                new ResidentReportsResponse.Benchmark(
                        residentAverage,
                        communityAverage,
                        calculateEfficientTarget(
                                communityAverage
                        )
                )
        );

        response.setMonthlyConsumption(
                buildMonthlyConsumption(
                        residentReadings
                )
        );

        response.setMonthlyCommunityAverage(
                buildMonthlyCommunityAverage(
                        communityReadings
                )
        );



        response.setDailyUsage(
                buildReadingUsage(
                        residentReadings
                )
        );

        response.setBillingHistory(
                buildBillingHistory(
                        invoices
                )
        );

        return response;
    }


    // =========================================================
// OVERALL RESIDENT REPORT PDF
// =========================================================

    @Transactional(readOnly = true)
    public byte[] generateOverallResidentReportPdf() {

        User currentUser =
                authenticationService.getCurrentUser();

        if (!"RESIDENT".equalsIgnoreCase(
                currentUser.getRole()
        )) {

            throw new RuntimeException(
                    "Only residents can download reports"
            );
        }

        return residentBillPdfService
                .generateOverallResidentReportPdf(
                        currentUser.getId()
                );
    }


    // =========================================================
    // TOTAL CONSUMPTION
    // =========================================================

    private BigDecimal calculateTotalConsumption(
            List<MeterReading> readings
    ) {

        BigDecimal total = BigDecimal.ZERO;

        for (MeterReading reading : readings) {

            if (reading.getMonthlyUsage() != null) {

                total = total.add(
                        BigDecimal.valueOf(
                                reading.getMonthlyUsage()
                        )
                );
            }
        }

        return round(total);
    }

    // =========================================================
    // MONTHLY AVERAGE
    // =========================================================

    private BigDecimal calculateMonthlyAverage(
            List<MeterReading> readings
    ) {

        if (readings.isEmpty()) {
            return BigDecimal.ZERO;
        }

        Map<String, BigDecimal> monthlyTotals =
                new LinkedHashMap<>();

        for (MeterReading reading : readings) {

            if (reading.getReadingDate() == null ||
                    reading.getMonthlyUsage() == null) {

                continue;
            }

            String monthKey =
                    reading.getReadingDate()
                            .getYear()
                            + "-"
                            + reading.getReadingDate()
                            .getMonthValue();

            monthlyTotals.merge(
                    monthKey,
                    BigDecimal.valueOf(
                            reading.getMonthlyUsage()
                    ),
                    BigDecimal::add
            );
        }

        if (monthlyTotals.isEmpty()) {
            return BigDecimal.ZERO;
        }

        BigDecimal total =
                monthlyTotals.values()
                        .stream()
                        .reduce(
                                BigDecimal.ZERO,
                                BigDecimal::add
                        );

        return total.divide(
                BigDecimal.valueOf(
                        monthlyTotals.size()
                ),
                2,
                RoundingMode.HALF_UP
        );
    }


    // =========================================================
    // COMMUNITY AVERAGE
    // =========================================================

    private BigDecimal calculateCommunityAverage(
            List<MeterReading> readings
    ) {

        if (readings.isEmpty()) {
            return BigDecimal.ZERO;
        }

        Map<Long, Map<String, BigDecimal>>
                residentMonthlyUsage =
                new LinkedHashMap<>();

        for (MeterReading reading : readings) {

            if (reading.getResident() == null ||
                    reading.getReadingDate() == null ||
                    reading.getMonthlyUsage() == null) {

                continue;
            }

            Long residentId =
                    reading.getResident().getId();

            String monthKey =
                    reading.getReadingDate()
                            .getYear()
                            + "-"
                            + reading.getReadingDate()
                            .getMonthValue();

            residentMonthlyUsage
                    .computeIfAbsent(
                            residentId,
                            key -> new LinkedHashMap<>()
                    )
                    .merge(
                            monthKey,
                            BigDecimal.valueOf(
                                    reading.getMonthlyUsage()
                            ),
                            BigDecimal::add
                    );
        }

        if (residentMonthlyUsage.isEmpty()) {
            return BigDecimal.ZERO;
        }

        List<BigDecimal> residentAverages =
                new ArrayList<>();

        for (Map<String, BigDecimal> monthly :
                residentMonthlyUsage.values()) {

            if (monthly.isEmpty()) {
                continue;
            }

            BigDecimal total =
                    monthly.values()
                            .stream()
                            .reduce(
                                    BigDecimal.ZERO,
                                    BigDecimal::add
                            );

            BigDecimal average =
                    total.divide(
                            BigDecimal.valueOf(
                                    monthly.size()
                            ),
                            2,
                            RoundingMode.HALF_UP
                    );

            residentAverages.add(average);
        }

        if (residentAverages.isEmpty()) {
            return BigDecimal.ZERO;
        }

        BigDecimal total =
                residentAverages
                        .stream()
                        .reduce(
                                BigDecimal.ZERO,
                                BigDecimal::add
                        );

        return total.divide(
                BigDecimal.valueOf(
                        residentAverages.size()
                ),
                2,
                RoundingMode.HALF_UP
        );
    }

    // =========================================================
    // EFFICIENCY
    // =========================================================

    private BigDecimal calculateEfficiency(
            BigDecimal residentAverage,
            BigDecimal communityAverage
    ) {

        if (communityAverage == null ||
                communityAverage.compareTo(
                        BigDecimal.ZERO
                ) == 0) {

            return BigDecimal.ZERO;
        }

        BigDecimal difference =
                residentAverage.subtract(
                        communityAverage
                );

        BigDecimal percentage =
                difference
                        .divide(
                                communityAverage,
                                4,
                                RoundingMode.HALF_UP
                        )
                        .multiply(
                                BigDecimal.valueOf(100)
                        );

        return percentage
                .abs()
                .setScale(
                        0,
                        RoundingMode.HALF_UP
                );
    }

    // =========================================================
    // CONSERVATION SCORE
    // =========================================================

    private BigDecimal calculateConservationScore(
            BigDecimal residentAverage,
            BigDecimal communityAverage
    ) {

        if (communityAverage == null ||
                communityAverage.compareTo(
                        BigDecimal.ZERO
                ) == 0) {

            return BigDecimal.ZERO;
        }

        BigDecimal ratio =
                residentAverage.divide(
                        communityAverage,
                        4,
                        RoundingMode.HALF_UP
                );

        BigDecimal score =
                BigDecimal.valueOf(100)
                        .subtract(
                                ratio
                                        .subtract(
                                                BigDecimal.ONE
                                        )
                                        .multiply(
                                                BigDecimal.valueOf(100)
                                        )
                        );

        if (score.compareTo(
                BigDecimal.ZERO
        ) < 0) {

            score = BigDecimal.ZERO;
        }

        if (score.compareTo(
                BigDecimal.valueOf(100)
        ) > 0) {

            score =
                    BigDecimal.valueOf(100);
        }

        return score.setScale(
                0,
                RoundingMode.HALF_UP
        );
    }

    // =========================================================
    // EFFICIENT TARGET
    // =========================================================

    private BigDecimal calculateEfficientTarget(
            BigDecimal communityAverage
    ) {

        if (communityAverage == null) {
            return BigDecimal.ZERO;
        }

        return communityAverage
                .multiply(
                        BigDecimal.valueOf(0.70)
                )
                .setScale(
                        2,
                        RoundingMode.HALF_UP
                );
    }

// =========================================================
// MONTHLY CONSUMPTION
// =========================================================

    private List<ResidentReportsResponse.MonthlyConsumption>
    buildMonthlyConsumption(
            List<MeterReading> readings
    ) {

        Map<String, BigDecimal> monthly =
                new LinkedHashMap<>();

        for (MeterReading reading : readings) {

            if (reading.getReadingDate() == null ||
                    reading.getMonthlyUsage() == null) {

                continue;
            }

            LocalDate date =
                    reading.getReadingDate();

            String key =
                    date.getYear()
                            + "-"
                            + String.format(
                            "%02d",
                            date.getMonthValue()
                    );

            monthly.merge(
                    key,
                    BigDecimal.valueOf(
                            reading.getMonthlyUsage()
                    ),
                    BigDecimal::add
            );
        }

        List<ResidentReportsResponse.MonthlyConsumption>
                result =
                new ArrayList<>();

        monthly.entrySet()
                .stream()
                .sorted(
                        Map.Entry.comparingByKey()
                )
                .forEach(entry -> {

                    String[] parts =
                            entry.getKey()
                                    .split("-");

                    int year =
                            Integer.parseInt(
                                    parts[0]
                            );

                    int month =
                            Integer.parseInt(
                                    parts[1]
                            );

                    String monthName =
                            java.time.Month
                                    .of(month)
                                    .getDisplayName(
                                            TextStyle.SHORT,
                                            Locale.ENGLISH
                                    );

                    result.add(
                            new ResidentReportsResponse
                                    .MonthlyConsumption(
                                    monthName
                                            + " "
                                            + year,
                                    round(
                                            entry.getValue()
                                    )
                            )
                    );
                });

        return result;
    }



// =========================================================
// MONTHLY COMMUNITY AVERAGE
// =========================================================

    private List<ResidentReportsResponse.MonthlyCommunityAverage>
    buildMonthlyCommunityAverage(
            List<MeterReading> readings
    ) {

        Map<String, Map<Long, BigDecimal>>
                monthlyResidentUsage =
                new LinkedHashMap<>();

        for (MeterReading reading : readings) {

            if (reading.getResident() == null ||
                    reading.getReadingDate() == null ||
                    reading.getMonthlyUsage() == null) {

                continue;
            }

            LocalDate date =
                    reading.getReadingDate();

            String key =
                    date.getYear()
                            + "-"
                            + String.format(
                            "%02d",
                            date.getMonthValue()
                    );

            Long residentId =
                    reading.getResident().getId();

            monthlyResidentUsage
                    .computeIfAbsent(
                            key,
                            value -> new LinkedHashMap<>()
                    )
                    .merge(
                            residentId,
                            BigDecimal.valueOf(
                                    reading.getMonthlyUsage()
                            ),
                            BigDecimal::add
                    );
        }

        List<ResidentReportsResponse.MonthlyCommunityAverage>
                result =
                new ArrayList<>();

        monthlyResidentUsage.entrySet()
                .stream()
                .sorted(
                        Map.Entry.comparingByKey()
                )
                .forEach(entry -> {

                    String key =
                            entry.getKey();

                    Map<Long, BigDecimal>
                            residentUsage =
                            entry.getValue();

                    if (residentUsage.isEmpty()) {
                        return;
                    }

                    BigDecimal total =
                            residentUsage.values()
                                    .stream()
                                    .reduce(
                                            BigDecimal.ZERO,
                                            BigDecimal::add
                                    );

                    BigDecimal average =
                            total.divide(
                                    BigDecimal.valueOf(
                                            residentUsage.size()
                                    ),
                                    2,
                                    RoundingMode.HALF_UP
                            );

                    String[] parts =
                            key.split("-");

                    int year =
                            Integer.parseInt(
                                    parts[0]
                            );

                    int month =
                            Integer.parseInt(
                                    parts[1]
                            );

                    String monthName =
                            java.time.Month
                                    .of(month)
                                    .getDisplayName(
                                            TextStyle.SHORT,
                                            Locale.ENGLISH
                                    );

                    result.add(
                            new ResidentReportsResponse
                                    .MonthlyCommunityAverage(
                                    monthName
                                            + " "
                                            + year,
                                    round(average)
                            )
                    );
                });

        return result;
    }



    // =========================================================
    // READING USAGE
    // =========================================================

    private List<ResidentReportsResponse.DailyUsage>
    buildReadingUsage(
            List<MeterReading> readings
    ) {

        List<ResidentReportsResponse.DailyUsage>
                result =
                new ArrayList<>();

        List<MeterReading> sorted =
                readings.stream()
                        .filter(
                                reading ->
                                        reading.getReadingDate()
                                                != null
                        )
                        .sorted(
                                Comparator.comparing(
                                        MeterReading::getReadingDate
                                )
                        )
                        .toList();

        for (MeterReading reading : sorted) {

            BigDecimal usage =
                    reading.getMonthlyUsage() == null
                            ? BigDecimal.ZERO
                            : BigDecimal.valueOf(
                            reading.getMonthlyUsage()
                    );
            String day =
                    reading.getReadingDate()
                            .format(
                                    DateTimeFormatter.ofPattern(
                                            "dd"
                                    )
                            );

            result.add(
                    new ResidentReportsResponse
                            .DailyUsage(
                            day,
                            round(usage),
                            reading.getReadingDate()
                    )
            );
        }

        return result;
    }

    // =========================================================
    // OUTSTANDING DUES
    // =========================================================

    private BigDecimal calculateOutstandingDues(
            List<Invoice> invoices
    ) {

        BigDecimal outstanding =
                BigDecimal.ZERO;

        for (Invoice invoice : invoices) {

            if ("PAID".equalsIgnoreCase(
                    invoice.getStatus()
            )) {
                continue;
            }

            BigDecimal total =
                    invoice.getTotalAmount() == null
                            ? BigDecimal.ZERO
                            : invoice.getTotalAmount();

            BigDecimal paid =
                    calculatePaidAmount(
                            invoice.getId()
                    );

            BigDecimal remaining =
                    total.subtract(paid);

            if (remaining.compareTo(
                    BigDecimal.ZERO
            ) > 0) {

                outstanding =
                        outstanding.add(
                                remaining
                        );
            }
        }

        return round(outstanding);
    }

    // =========================================================
    // BILLING HISTORY
    // =========================================================

    private List<ResidentReportsResponse.BillingHistory>
    buildBillingHistory(
            List<Invoice> invoices
    ) {

        List<ResidentReportsResponse.BillingHistory>
                result =
                new ArrayList<>();

        for (Invoice invoice : invoices) {

            BigDecimal total =
                    invoice.getTotalAmount() == null
                            ? BigDecimal.ZERO
                            : invoice.getTotalAmount();

            BigDecimal paid;
            BigDecimal remaining;
            String status;

            if ("PAID".equalsIgnoreCase(
                    invoice.getStatus()
            )) {

                paid = total;
                remaining = BigDecimal.ZERO;
                status = "PAID";

            } else {

                paid = calculatePaidAmount(
                        invoice.getId()
                );

                remaining =
                        total.subtract(paid);

                if (remaining.compareTo(
                        BigDecimal.ZERO
                ) < 0) {

                    remaining =
                            BigDecimal.ZERO;
                }

                status = "UNPAID";
            }

            String period = "";

            if (invoice.getBillingCycle() != null) {

                period =
                        invoice.getBillingCycle()
                                .getCycleName();
            }

            ResidentReportsResponse.BillingHistory
                    item =
                    new ResidentReportsResponse
                            .BillingHistory();

            item.setInvoiceId(
                    invoice.getId()
            );

            item.setInvoiceNumber(
                    invoice.getInvoiceNumber()
            );

            item.setPeriod(
                    period
            );

            item.setConsumption(
                    invoice.getConsumptionKl() == null
                            ? BigDecimal.ZERO
                            : invoice.getConsumptionKl()
            );

            item.setAmount(
                    total
            );

            item.setPaidAmount(
                    round(paid)
            );

            item.setRemainingAmount(
                    round(remaining)
            );

            item.setStatus(
                    status
            );

            item.setDueDate(
                    invoice.getDueDate()
            );

            item.setGeneratedAt(
                    invoice.getGeneratedAt()
            );

            result.add(item);
        }

        return result;
    }
    // =========================================================
    // PAID AMOUNT
    // =========================================================

    private BigDecimal calculatePaidAmount(
            Long invoiceId
    ) {

        List<Payment> payments =
                paymentRepository
                        .findByInvoiceIdOrderByPaymentDateDesc(
                                invoiceId
                        );

        BigDecimal totalPaid =
                BigDecimal.ZERO;

        for (Payment payment : payments) {

            if (payment.getAmount() != null) {

                totalPaid =
                        totalPaid.add(
                                payment.getAmount()
                        );
            }
        }

        return totalPaid;
    }

    // =========================================================
    // ROUND
    // =========================================================

    private BigDecimal round(
            BigDecimal value
    ) {

        if (value == null) {
            return BigDecimal.ZERO;
        }

        return value.setScale(
                2,
                RoundingMode.HALF_UP
        );
    }
}