package com.wm.wm.service;

import com.wm.wm.entity.Invoice;
import com.wm.wm.entity.InvoiceItem;
import com.wm.wm.entity.Payment;
import com.wm.wm.repository.InvoiceItemRepository;
import com.wm.wm.repository.InvoiceRepository;
import com.wm.wm.repository.PaymentRepository;
import com.wm.wm.entity.TariffPlan;
import com.wm.wm.entity.TariffTier;
import com.wm.wm.repository.TariffPlanRepository;
import com.wm.wm.repository.TariffTierRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
public class InvoiceMigrationService {

    private final InvoiceRepository invoiceRepository;
    private final InvoiceItemRepository invoiceItemRepository;
    private final PaymentRepository paymentRepository;
    private final TariffPlanRepository tariffPlanRepository;
    private final TariffTierRepository tariffTierRepository;
    public InvoiceMigrationService(
            InvoiceRepository invoiceRepository,
            InvoiceItemRepository invoiceItemRepository,
            PaymentRepository paymentRepository,
            TariffPlanRepository tariffPlanRepository,
            TariffTierRepository tariffTierRepository
    ) {
        this.invoiceRepository = invoiceRepository;
        this.invoiceItemRepository = invoiceItemRepository;
        this.paymentRepository = paymentRepository;
        this.tariffPlanRepository = tariffPlanRepository;
        this.tariffTierRepository = tariffTierRepository;
    }


    // =========================================================
    // MIGRATE ALL EXISTING INVOICES
    // =========================================================

    @Transactional
    public void migrateExistingInvoices() {

        List<Invoice> invoices =
                invoiceRepository.findAll();

        for (Invoice invoice : invoices) {

            migrateInvoice(invoice);
        }
    }


    // =========================================================
    // MIGRATE ONE INVOICE
    // =========================================================

    private void migrateInvoice(
            Invoice invoice
    ) {

        // -----------------------------------------------------
        // 1. GET EXISTING INVOICE VALUES
        // -----------------------------------------------------

        BigDecimal consumption =
                invoice.getConsumptionKl();

        if (consumption == null) {
            consumption = BigDecimal.ZERO;
        }

        consumption =
                consumption.setScale(
                        2,
                        RoundingMode.HALF_UP
                );


        BigDecimal baseWaterRate =
                invoice.getBaseWaterRate();

        if (baseWaterRate == null ||
                baseWaterRate.compareTo(
                        BigDecimal.ZERO
                ) <= 0) {

            baseWaterRate =
                    new BigDecimal("5.00");
        }

        baseWaterRate =
                baseWaterRate.setScale(
                        2,
                        RoundingMode.HALF_UP
                );


        BigDecimal tariffCharge =
                invoice.getWaterCharge();

        if (tariffCharge == null) {
            tariffCharge = BigDecimal.ZERO;
        }

        tariffCharge =
                tariffCharge.setScale(
                        2,
                        RoundingMode.HALF_UP
                );


        BigDecimal communityWaterCost =
                invoice.getSharedAreaCharge();

        if (communityWaterCost == null) {
            communityWaterCost = BigDecimal.ZERO;
        }

        communityWaterCost =
                communityWaterCost.setScale(
                        2,
                        RoundingMode.HALF_UP
                );


        BigDecimal adjustment =
                invoice.getAdjustment();

        if (adjustment == null) {
            adjustment = BigDecimal.ZERO;
        }

        adjustment =
                adjustment.setScale(
                        2,
                        RoundingMode.HALF_UP
                );


        // -----------------------------------------------------
        // 2. READ EXISTING ITEMS
        //
        // We preserve existing late fees only.
        // Old WATER_CHARGE items will be removed.
        // -----------------------------------------------------

        List<InvoiceItem> oldItems =
                invoiceItemRepository
                        .findByInvoiceId(
                                invoice.getId()
                        );


        BigDecimal existingLateFee =
                BigDecimal.ZERO;

        String lateFeeDescription =
                "Late Payment Fee";


        for (InvoiceItem item : oldItems) {

            if (item.getItemType() != null &&
                    "LATE_FEE".equalsIgnoreCase(
                            item.getItemType()
                    )) {

                BigDecimal amount =
                        item.getAmount();

                if (amount != null) {

                    existingLateFee =
                            existingLateFee.add(
                                    amount
                            );
                }

                if (item.getDescription() != null &&
                        !item.getDescription().isBlank()) {

                    lateFeeDescription =
                            item.getDescription();
                }
            }
        }


        existingLateFee =
                existingLateFee.setScale(
                        2,
                        RoundingMode.HALF_UP
                );


        // -----------------------------------------------------
        // 3. CALCULATE BASE WATER PRICE
        //
        // Consumption × Base Water Rate
        // -----------------------------------------------------

        BigDecimal baseWaterPrice =
                consumption
                        .multiply(baseWaterRate)
                        .setScale(
                                2,
                                RoundingMode.HALF_UP
                        );


        // -----------------------------------------------------
        // 4. CALCULATE FINAL INVOICE TOTAL
        //
        // Base Water Price
        // + Tariff Charge
        // + Community Water Cost
        // + Adjustment
        // + Existing Late Fee
        //
        // IMPORTANT:
        // We do NOT carry forward any unexplained amount
        // from the old total.
        // -----------------------------------------------------

        BigDecimal totalAmount =
                baseWaterPrice
                        .add(tariffCharge)
                        .add(communityWaterCost)
                        .add(adjustment)
                        .add(existingLateFee)
                        .setScale(
                                2,
                                RoundingMode.HALF_UP
                        );


        // -----------------------------------------------------
        // 5. UPDATE INVOICE
        // -----------------------------------------------------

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


        // -----------------------------------------------------
        // 6. REBUILD INVOICE ITEMS
        //
        // Old WATER_CHARGE and duplicate tariff items are
        // removed and replaced with the new clean structure.
        // -----------------------------------------------------

        invoiceItemRepository
                .deleteByInvoiceId(
                        invoice.getId()
                );


        // -----------------------------------------------------
        // BASE WATER
        // -----------------------------------------------------

        InvoiceItem baseWaterItem =
                new InvoiceItem();

        baseWaterItem.setInvoice(
                invoice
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


// -----------------------------------------------------
// TARIFF
// -----------------------------------------------------

        if (tariffCharge.compareTo(
                BigDecimal.ZERO
        ) > 0) {

            Long communityId =
                    invoice.getBillingCycle()
                            .getCommunity()
                            .getId();

            List<TariffPlan> tariffPlans =
                    tariffPlanRepository
                            .findByCommunityIdOrderByCreatedAtDesc(
                                    communityId
                            );

            TariffPlan activePlan =
                    tariffPlans.stream()
                            .filter(plan ->
                                    Boolean.TRUE.equals(
                                            plan.getActive()
                                    )
                            )
                            .findFirst()
                            .orElse(null);

            if (activePlan != null) {

                List<TariffTier> tiers =
                        tariffTierRepository
                                .findByTariffPlanIdOrderByTierNumberAsc(
                                        activePlan.getId()
                                );

                BigDecimal migratedTariffCharge = BigDecimal.ZERO;

                for (TariffTier tier : tiers) {

                    BigDecimal from =
                            tier.getFromKl();

                    BigDecimal to =
                            tier.getToKl();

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

                    if (applicableVolume.compareTo(
                            BigDecimal.ZERO
                    ) <= 0) {

                        continue;
                    }

                    BigDecimal tierAmount =
                            applicableVolume
                                    .multiply(
                                            tier.getRatePerKl()
                                    )
                                    .setScale(
                                            2,
                                            RoundingMode.HALF_UP
                                    );

                    migratedTariffCharge =
                            migratedTariffCharge.add(tierAmount);

                    InvoiceItem tariffItem =
                            new InvoiceItem();

                    tariffItem.setInvoice(
                            invoice
                    );

                    tariffItem.setItemType(
                            "TARIFF"
                    );

                    tariffItem.setDescription(
                            "Tier " +
                                    tier.getTierNumber()
                    );

                    tariffItem.setQuantity(
                            applicableVolume.setScale(
                                    2,
                                    RoundingMode.HALF_UP
                            )
                    );

                    tariffItem.setRate(
                            tier.getRatePerKl()
                    );

                    tariffItem.setAmount(
                            tierAmount
                    );

                    invoiceItemRepository.save(
                            tariffItem
                    );
                }
            }
        }

        // -----------------------------------------------------
        // COMMUNITY WATER COST
        // -----------------------------------------------------

        if (communityWaterCost.compareTo(
                BigDecimal.ZERO
        ) > 0) {

            InvoiceItem sharedItem =
                    new InvoiceItem();

            sharedItem.setInvoice(
                    invoice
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
        }


        // -----------------------------------------------------
        // ADJUSTMENT
        // -----------------------------------------------------

        if (adjustment.compareTo(
                BigDecimal.ZERO
        ) != 0) {

            InvoiceItem adjustmentItem =
                    new InvoiceItem();

            adjustmentItem.setInvoice(
                    invoice
            );

            adjustmentItem.setItemType(
                    "ADJUSTMENT"
            );

            adjustmentItem.setDescription(
                    "Adjustment"
            );

            adjustmentItem.setQuantity(
                    BigDecimal.ONE
            );

            adjustmentItem.setRate(
                    adjustment
            );

            adjustmentItem.setAmount(
                    adjustment
            );

            invoiceItemRepository.save(
                    adjustmentItem
            );
        }


        // -----------------------------------------------------
        // EXISTING LATE FEE
        //
        // Preserve old late fee.
        // Do NOT create a new late fee.
        // -----------------------------------------------------

        if (existingLateFee.compareTo(
                BigDecimal.ZERO
        ) > 0) {

            InvoiceItem lateFeeItem =
                    new InvoiceItem();

            lateFeeItem.setInvoice(
                    invoice
            );

            lateFeeItem.setItemType(
                    "LATE_FEE"
            );

            lateFeeItem.setDescription(
                    lateFeeDescription
            );

            lateFeeItem.setQuantity(
                    BigDecimal.ONE
            );

            lateFeeItem.setRate(
                    existingLateFee
            );

            lateFeeItem.setAmount(
                    existingLateFee
            );

            invoiceItemRepository.save(
                    lateFeeItem
            );
        }


        // -----------------------------------------------------
        // 7. NORMALIZE PAYMENTS
        //
        // Final rule:
        // One PAID invoice = exactly one full payment.
        //
        // Existing multiple payments are consolidated.
        // -----------------------------------------------------

        if ("PAID".equalsIgnoreCase(
                invoice.getStatus()
        )) {

            List<Payment> payments =
                    paymentRepository
                            .findByInvoiceIdOrderByPaymentDateDesc(
                                    invoice.getId()
                            );


            // -------------------------------------------------
            // ZERO-VALUE PAID INVOICE
            //
            // Example: invoices 6 and 12.
            // No payment record is required.
            // -------------------------------------------------

            if (totalAmount.compareTo(
                    BigDecimal.ZERO
            ) == 0) {

                for (Payment payment : payments) {

                    paymentRepository.delete(
                            payment
                    );
                }

            }

            // -------------------------------------------------
            // PAID INVOICE WITH POSITIVE AMOUNT
            // -------------------------------------------------

            else {

                if (payments.isEmpty()) {

                    throw new IllegalStateException(
                            "PAID invoice "
                                    + invoice.getId()
                                    + " has no payment record."
                    );
                }


                // Keep the newest payment record.
                Payment mainPayment =
                        payments.get(0);


                // Remove all older/duplicate payments.
                for (int i = 1;
                     i < payments.size();
                     i++) {

                    paymentRepository.delete(
                            payments.get(i)
                    );
                }


                // Make the remaining payment equal
                // to the complete invoice amount.
                mainPayment.setAmount(
                        totalAmount
                                .setScale(
                                        2,
                                        RoundingMode.HALF_UP
                                )
                );

                paymentRepository.save(
                        mainPayment
                );
            }
        }


        // -----------------------------------------------------
        // 8. SAVE INVOICE
        // -----------------------------------------------------

        invoiceRepository.save(
                invoice
        );
    }
}