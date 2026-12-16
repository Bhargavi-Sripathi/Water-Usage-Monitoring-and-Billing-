package com.wm.wm.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class AdminReportsResponse {

    private CommunitySummary community;
    private ReportSummary summary;
    private List<ReportPeriod> periods;
    private List<MonthlyConsumption> monthlyConsumption;
    private List<BillingSummary> billingSummary;
    private List<HouseholdComparison> householdComparison;
    private List<WaterBalance> waterBalance;

    public AdminReportsResponse() {
    }

    public CommunitySummary getCommunity() {
        return community;
    }

    public void setCommunity(CommunitySummary community) {
        this.community = community;
    }

    public ReportSummary getSummary() {
        return summary;
    }

    public void setSummary(ReportSummary summary) {
        this.summary = summary;
    }

    public List<ReportPeriod> getPeriods() {
        return periods;
    }

    public void setPeriods(List<ReportPeriod> periods) {
        this.periods = periods;
    }

    public List<MonthlyConsumption> getMonthlyConsumption() {
        return monthlyConsumption;
    }

    public void setMonthlyConsumption(List<MonthlyConsumption> monthlyConsumption) {
        this.monthlyConsumption = monthlyConsumption;
    }

    public List<BillingSummary> getBillingSummary() {
        return billingSummary;
    }

    public void setBillingSummary(List<BillingSummary> billingSummary) {
        this.billingSummary = billingSummary;
    }

    public List<HouseholdComparison> getHouseholdComparison() {
        return householdComparison;
    }

    public void setHouseholdComparison(List<HouseholdComparison> householdComparison) {
        this.householdComparison = householdComparison;
    }

    public List<WaterBalance> getWaterBalance() {
        return waterBalance;
    }

    public void setWaterBalance(List<WaterBalance> waterBalance) {
        this.waterBalance = waterBalance;
    }


    // ---------------------------------------------------------
    // Community Summary
    // ---------------------------------------------------------

    public static class CommunitySummary {

        private Long id;
        private String name;

        public CommunitySummary() {
        }

        public CommunitySummary(Long id, String name) {
            this.id = id;
            this.name = name;
        }

        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }
    }


    // ---------------------------------------------------------
    // Overall Report Summary
    // ---------------------------------------------------------

    public static class ReportSummary {

        private long residentCount;
        private BigDecimal totalConsumption;
        private BigDecimal totalBilled;
        private BigDecimal totalCollected;
        private BigDecimal outstanding;
        private BigDecimal collectionRate;

        public ReportSummary() {
        }

        public ReportSummary(
                long residentCount,
                BigDecimal totalConsumption,
                BigDecimal totalBilled,
                BigDecimal totalCollected,
                BigDecimal outstanding,
                BigDecimal collectionRate
        ) {
            this.residentCount = residentCount;
            this.totalConsumption = totalConsumption;
            this.totalBilled = totalBilled;
            this.totalCollected = totalCollected;
            this.outstanding = outstanding;
            this.collectionRate = collectionRate;
        }

        public long getResidentCount() {
            return residentCount;
        }

        public void setResidentCount(long residentCount) {
            this.residentCount = residentCount;
        }

        public BigDecimal getTotalConsumption() {
            return totalConsumption;
        }

        public void setTotalConsumption(BigDecimal totalConsumption) {
            this.totalConsumption = totalConsumption;
        }

        public BigDecimal getTotalBilled() {
            return totalBilled;
        }

        public void setTotalBilled(BigDecimal totalBilled) {
            this.totalBilled = totalBilled;
        }

        public BigDecimal getTotalCollected() {
            return totalCollected;
        }

        public void setTotalCollected(BigDecimal totalCollected) {
            this.totalCollected = totalCollected;
        }

        public BigDecimal getOutstanding() {
            return outstanding;
        }

        public void setOutstanding(BigDecimal outstanding) {
            this.outstanding = outstanding;
        }

        public BigDecimal getCollectionRate() {
            return collectionRate;
        }

        public void setCollectionRate(BigDecimal collectionRate) {
            this.collectionRate = collectionRate;
        }
    }


    // ---------------------------------------------------------
    // Billing Period
    // ---------------------------------------------------------

    public static class ReportPeriod {

        private Long billingCycleId;
        private String period;
        private LocalDate startDate;
        private LocalDate endDate;
        private LocalDate dueDate;

        public ReportPeriod() {
        }

        public ReportPeriod(
                Long billingCycleId,
                String period,
                LocalDate startDate,
                LocalDate endDate,
                LocalDate dueDate
        ) {
            this.billingCycleId = billingCycleId;
            this.period = period;
            this.startDate = startDate;
            this.endDate = endDate;
            this.dueDate = dueDate;
        }

        public Long getBillingCycleId() {
            return billingCycleId;
        }

        public void setBillingCycleId(Long billingCycleId) {
            this.billingCycleId = billingCycleId;
        }

        public String getPeriod() {
            return period;
        }

        public void setPeriod(String period) {
            this.period = period;
        }

        public LocalDate getStartDate() {
            return startDate;
        }

        public void setStartDate(LocalDate startDate) {
            this.startDate = startDate;
        }

        public LocalDate getEndDate() {
            return endDate;
        }

        public void setEndDate(LocalDate endDate) {
            this.endDate = endDate;
        }

        public LocalDate getDueDate() {
            return dueDate;
        }

        public void setDueDate(LocalDate dueDate) {
            this.dueDate = dueDate;
        }
    }


    // ---------------------------------------------------------
    // Monthly Consumption
    // ---------------------------------------------------------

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


    // ---------------------------------------------------------
    // Billing Summary
    // ---------------------------------------------------------

    public static class BillingSummary {

        private Long billingCycleId;
        private String period;
        private BigDecimal billed;
        private BigDecimal collected;
        private BigDecimal outstanding;
        private long invoiceCount;
        private long paidInvoiceCount;
        private long unpaidInvoiceCount;

        public BillingSummary() {
        }

        public BillingSummary(
                Long billingCycleId,
                String period,
                BigDecimal billed,
                BigDecimal collected,
                BigDecimal outstanding,
                long invoiceCount,
                long paidInvoiceCount,
                long unpaidInvoiceCount
        ) {
            this.billingCycleId = billingCycleId;
            this.period = period;
            this.billed = billed;
            this.collected = collected;
            this.outstanding = outstanding;
            this.invoiceCount = invoiceCount;
            this.paidInvoiceCount = paidInvoiceCount;
            this.unpaidInvoiceCount = unpaidInvoiceCount;
        }

        public Long getBillingCycleId() {
            return billingCycleId;
        }

        public void setBillingCycleId(Long billingCycleId) {
            this.billingCycleId = billingCycleId;
        }

        public String getPeriod() {
            return period;
        }

        public void setPeriod(String period) {
            this.period = period;
        }

        public BigDecimal getBilled() {
            return billed;
        }

        public void setBilled(BigDecimal billed) {
            this.billed = billed;
        }

        public BigDecimal getCollected() {
            return collected;
        }

        public void setCollected(BigDecimal collected) {
            this.collected = collected;
        }

        public BigDecimal getOutstanding() {
            return outstanding;
        }

        public void setOutstanding(BigDecimal outstanding) {
            this.outstanding = outstanding;
        }

        public long getInvoiceCount() {
            return invoiceCount;
        }

        public void setInvoiceCount(long invoiceCount) {
            this.invoiceCount = invoiceCount;
        }

        public long getPaidInvoiceCount() {
            return paidInvoiceCount;
        }

        public void setPaidInvoiceCount(long paidInvoiceCount) {
            this.paidInvoiceCount = paidInvoiceCount;
        }

        public long getUnpaidInvoiceCount() {
            return unpaidInvoiceCount;
        }

        public void setUnpaidInvoiceCount(long unpaidInvoiceCount) {
            this.unpaidInvoiceCount = unpaidInvoiceCount;
        }
    }


    // ---------------------------------------------------------
    // Household Comparison
    // ---------------------------------------------------------

    public static class HouseholdComparison {

        private Long billingCycleId;
        private String period;
        private Long residentId;
        private String residentName;
        private String flatNumber;
        private BigDecimal consumption;

        public HouseholdComparison() {
        }

        public HouseholdComparison(
                Long billingCycleId,
                String period,
                Long residentId,
                String residentName,
                String flatNumber,
                BigDecimal consumption
        ) {
            this.billingCycleId = billingCycleId;
            this.period = period;
            this.residentId = residentId;
            this.residentName = residentName;
            this.flatNumber = flatNumber;
            this.consumption = consumption;
        }

        public Long getBillingCycleId() {
            return billingCycleId;
        }

        public void setBillingCycleId(Long billingCycleId) {
            this.billingCycleId = billingCycleId;
        }

        public String getPeriod() {
            return period;
        }

        public void setPeriod(String period) {
            this.period = period;
        }

        public Long getResidentId() {
            return residentId;
        }

        public void setResidentId(Long residentId) {
            this.residentId = residentId;
        }

        public String getResidentName() {
            return residentName;
        }

        public void setResidentName(String residentName) {
            this.residentName = residentName;
        }

        public String getFlatNumber() {
            return flatNumber;
        }

        public void setFlatNumber(String flatNumber) {
            this.flatNumber = flatNumber;
        }

        public BigDecimal getConsumption() {
            return consumption;
        }

        public void setConsumption(BigDecimal consumption) {
            this.consumption = consumption;
        }
    }


    // ---------------------------------------------------------
    // Water Balance
    // ---------------------------------------------------------

    public static class WaterBalance {

        private String month;
        private BigDecimal purchasedKl;
        private BigDecimal meteredConsumptionKl;
        private BigDecimal differenceKl;

        public WaterBalance() {
        }

        public WaterBalance(
                String month,
                BigDecimal purchasedKl,
                BigDecimal meteredConsumptionKl,
                BigDecimal differenceKl
        ) {
            this.month = month;
            this.purchasedKl = purchasedKl;
            this.meteredConsumptionKl = meteredConsumptionKl;
            this.differenceKl = differenceKl;
        }

        public String getMonth() {
            return month;
        }

        public void setMonth(String month) {
            this.month = month;
        }

        public BigDecimal getPurchasedKl() {
            return purchasedKl;
        }

        public void setPurchasedKl(BigDecimal purchasedKl) {
            this.purchasedKl = purchasedKl;
        }

        public BigDecimal getMeteredConsumptionKl() {
            return meteredConsumptionKl;
        }

        public void setMeteredConsumptionKl(BigDecimal meteredConsumptionKl) {
            this.meteredConsumptionKl = meteredConsumptionKl;
        }

        public BigDecimal getDifferenceKl() {
            return differenceKl;
        }

        public void setDifferenceKl(BigDecimal differenceKl) {
            this.differenceKl = differenceKl;
        }
    }
}