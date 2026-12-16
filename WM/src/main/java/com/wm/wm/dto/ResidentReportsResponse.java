package com.wm.wm.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public class ResidentReportsResponse {

    // =========================================================
    // SUMMARY
    // =========================================================

    private BigDecimal totalConsumption;
    private BigDecimal monthlyAverage;
    private BigDecimal efficiency;
    private BigDecimal outstandingDues;
    private BigDecimal conservationScore;

    // =========================================================
    // BENCHMARK
    // =========================================================

    private Benchmark benchmark;

    // =========================================================
    // MONTHLY CONSUMPTION
    // =========================================================

    private List<MonthlyConsumption> monthlyConsumption;



    private List<MonthlyCommunityAverage>
            monthlyCommunityAverage;

    // =========================================================
    // READING / DAILY USAGE
    // =========================================================

    private List<DailyUsage> dailyUsage;

    // =========================================================
    // BILLING HISTORY
    // =========================================================

    private List<BillingHistory> billingHistory;

    // =========================================================
    // GETTERS & SETTERS
    // =========================================================

    public BigDecimal getTotalConsumption() {
        return totalConsumption;
    }

    public void setTotalConsumption(BigDecimal totalConsumption) {
        this.totalConsumption = totalConsumption;
    }

    public BigDecimal getMonthlyAverage() {
        return monthlyAverage;
    }

    public void setMonthlyAverage(BigDecimal monthlyAverage) {
        this.monthlyAverage = monthlyAverage;
    }

    public BigDecimal getEfficiency() {
        return efficiency;
    }

    public void setEfficiency(BigDecimal efficiency) {
        this.efficiency = efficiency;
    }

    public BigDecimal getOutstandingDues() {
        return outstandingDues;
    }

    public void setOutstandingDues(BigDecimal outstandingDues) {
        this.outstandingDues = outstandingDues;
    }

    public BigDecimal getConservationScore() {
        return conservationScore;
    }

    public void setConservationScore(BigDecimal conservationScore) {
        this.conservationScore = conservationScore;
    }

    public Benchmark getBenchmark() {
        return benchmark;
    }

    public void setBenchmark(Benchmark benchmark) {
        this.benchmark = benchmark;
    }

    public List<MonthlyConsumption> getMonthlyConsumption() {
        return monthlyConsumption;
    }

    public void setMonthlyConsumption(
            List<MonthlyConsumption> monthlyConsumption
    ) {
        this.monthlyConsumption = monthlyConsumption;
    }

    public List<DailyUsage> getDailyUsage() {
        return dailyUsage;
    }

    public void setDailyUsage(List<DailyUsage> dailyUsage) {
        this.dailyUsage = dailyUsage;
    }

    public List<BillingHistory> getBillingHistory() {
        return billingHistory;
    }

    public void setBillingHistory(
            List<BillingHistory> billingHistory
    ) {
        this.billingHistory = billingHistory;
    }


    public List<MonthlyCommunityAverage>
    getMonthlyCommunityAverage() {

        return monthlyCommunityAverage;
    }

    public void setMonthlyCommunityAverage(
            List<MonthlyCommunityAverage>
                    monthlyCommunityAverage
    ) {

        this.monthlyCommunityAverage =
                monthlyCommunityAverage;
    }

    // =========================================================
    // BENCHMARK DTO
    // =========================================================

    public static class Benchmark {

        private BigDecimal resident;
        private BigDecimal communityAverage;
        private BigDecimal efficientTarget;

        public Benchmark() {
        }

        public Benchmark(
                BigDecimal resident,
                BigDecimal communityAverage,
                BigDecimal efficientTarget
        ) {
            this.resident = resident;
            this.communityAverage = communityAverage;
            this.efficientTarget = efficientTarget;
        }

        public BigDecimal getResident() {
            return resident;
        }

        public void setResident(BigDecimal resident) {
            this.resident = resident;
        }

        public BigDecimal getCommunityAverage() {
            return communityAverage;
        }

        public void setCommunityAverage(
                BigDecimal communityAverage
        ) {
            this.communityAverage = communityAverage;
        }

        public BigDecimal getEfficientTarget() {
            return efficientTarget;
        }

        public void setEfficientTarget(
                BigDecimal efficientTarget
        ) {
            this.efficientTarget = efficientTarget;
        }
    }

    // =========================================================
    // MONTHLY CONSUMPTION DTO
    // =========================================================

    public static class MonthlyConsumption {

        private String month;
        private BigDecimal value;

        public MonthlyConsumption() {
        }

        public MonthlyConsumption(
                String month,
                BigDecimal value
        ) {
            this.month = month;
            this.value = value;
        }

        public String getMonth() {
            return month;
        }

        public void setMonth(String month) {
            this.month = month;
        }

        public BigDecimal getValue() {
            return value;
        }

        public void setValue(BigDecimal value) {
            this.value = value;
        }
    }


    // =========================================================
// MONTHLY COMMUNITY AVERAGE DTO
// =========================================================

    public static class MonthlyCommunityAverage {

        private String month;
        private BigDecimal value;

        public MonthlyCommunityAverage() {
        }

        public MonthlyCommunityAverage(
                String month,
                BigDecimal value
        ) {
            this.month = month;
            this.value = value;
        }

        public String getMonth() {
            return month;
        }

        public void setMonth(String month) {
            this.month = month;
        }

        public BigDecimal getValue() {
            return value;
        }

        public void setValue(BigDecimal value) {
            this.value = value;
        }
    }

    // =========================================================
    // DAILY / READING USAGE DTO
    // =========================================================

    public static class DailyUsage {

        private String day;
        private BigDecimal value;
        private LocalDate readingDate;

        public DailyUsage() {
        }

        public DailyUsage(
                String day,
                BigDecimal value,
                LocalDate readingDate
        ) {
            this.day = day;
            this.value = value;
            this.readingDate = readingDate;
        }

        public String getDay() {
            return day;
        }

        public void setDay(String day) {
            this.day = day;
        }

        public BigDecimal getValue() {
            return value;
        }

        public void setValue(BigDecimal value) {
            this.value = value;
        }

        public LocalDate getReadingDate() {
            return readingDate;
        }

        public void setReadingDate(LocalDate readingDate) {
            this.readingDate = readingDate;
        }
    }

    // =========================================================
    // BILLING HISTORY DTO
    // =========================================================

    public static class BillingHistory {

        private Long invoiceId;
        private String invoiceNumber;
        private String period;
        private BigDecimal consumption;
        private BigDecimal amount;
        private BigDecimal paidAmount;
        private BigDecimal remainingAmount;
        private String status;
        private LocalDate dueDate;
        private LocalDateTime generatedAt;

        public BillingHistory() {
        }

        public Long getInvoiceId() {
            return invoiceId;
        }

        public void setInvoiceId(Long invoiceId) {
            this.invoiceId = invoiceId;
        }

        public String getInvoiceNumber() {
            return invoiceNumber;
        }

        public void setInvoiceNumber(String invoiceNumber) {
            this.invoiceNumber = invoiceNumber;
        }

        public String getPeriod() {
            return period;
        }

        public void setPeriod(String period) {
            this.period = period;
        }

        public BigDecimal getConsumption() {
            return consumption;
        }

        public void setConsumption(BigDecimal consumption) {
            this.consumption = consumption;
        }

        public BigDecimal getAmount() {
            return amount;
        }

        public void setAmount(BigDecimal amount) {
            this.amount = amount;
        }

        public BigDecimal getPaidAmount() {
            return paidAmount;
        }

        public void setPaidAmount(BigDecimal paidAmount) {
            this.paidAmount = paidAmount;
        }

        public BigDecimal getRemainingAmount() {
            return remainingAmount;
        }

        public void setRemainingAmount(
                BigDecimal remainingAmount
        ) {
            this.remainingAmount = remainingAmount;
        }

        public String getStatus() {
            return status;
        }

        public void setStatus(String status) {
            this.status = status;
        }

        public LocalDate getDueDate() {
            return dueDate;
        }

        public void setDueDate(LocalDate dueDate) {
            this.dueDate = dueDate;
        }

        public LocalDateTime getGeneratedAt() {
            return generatedAt;
        }

        public void setGeneratedAt(LocalDateTime generatedAt) {
            this.generatedAt = generatedAt;
        }
    }
}