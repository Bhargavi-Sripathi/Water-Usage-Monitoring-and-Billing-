package com.wm.wm.service;

import com.wm.wm.entity.Invoice;
import com.wm.wm.entity.InvoiceItem;
import com.wm.wm.entity.Payment;
import com.wm.wm.entity.PaymentDelaySlab;
import com.wm.wm.repository.InvoiceItemRepository;
import com.wm.wm.repository.InvoiceRepository;
import com.wm.wm.repository.PaymentDelaySlabRepository;
import com.wm.wm.repository.PaymentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.wm.wm.repository.NotificationRepository;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;

@Service
public class LateFeeService {

    private final InvoiceRepository invoiceRepository;
    private final InvoiceItemRepository invoiceItemRepository;
    private final PaymentRepository paymentRepository;
    private final PaymentDelaySlabRepository slabRepository;
    private final NotificationService notificationService;
    private final NotificationRepository notificationRepository;
    private final EmailService emailService;
    public LateFeeService(
            InvoiceRepository invoiceRepository,
            InvoiceItemRepository invoiceItemRepository,
            PaymentRepository paymentRepository,
            PaymentDelaySlabRepository slabRepository,
            NotificationService notificationService,
            NotificationRepository notificationRepository,
            EmailService emailService
    ) {
        this.invoiceRepository = invoiceRepository;
        this.invoiceItemRepository = invoiceItemRepository;
        this.paymentRepository = paymentRepository;
        this.slabRepository = slabRepository;
        this.notificationService = notificationService;
        this.notificationRepository = notificationRepository;
        this.emailService = emailService;
    }


    // ============================================================
    // APPLY LATE FEE TO ONE INVOICE
    // ============================================================

    @Transactional
    public Invoice applyLateFee(
            Long invoiceId
    ) {

        Invoice invoice =
                invoiceRepository.findById(invoiceId)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Invoice not found"
                                )
                        );
        if ("PAID".equalsIgnoreCase(invoice.getStatus())) {
            return invoice;
        }


        if (invoice.getDueDate() == null) {
            return invoice;
        }


        // Already fully paid
        BigDecimal paid =
                getPaidAmount(invoiceId);

        BigDecimal currentTotal =
                invoice.getTotalAmount()
                        .setScale(
                                2,
                                RoundingMode.HALF_UP
                        );

        if (paid.compareTo(currentTotal) >= 0) {

            if (!"PAID".equalsIgnoreCase(
                    invoice.getStatus()
            )) {

                invoice.setStatus("PAID");
                invoiceRepository.save(invoice);
            }

            return invoice;
        }


        LocalDate today =
                LocalDate.now();


        /*
         * Due date has not passed.
         */
        if (!today.isAfter(
                invoice.getDueDate()
        )) {

            return invoice;
        }


        long delayDays =
                ChronoUnit.DAYS.between(
                        invoice.getDueDate(),
                        today
                );
        if (invoice.getUser() == null ||
                invoice.getBillingCycle() == null ||
                invoice.getBillingCycle().getCommunity() == null) {

            return invoice;
        }

        Long communityId =
                invoice.getBillingCycle()
                        .getCommunity()
                        .getId();


        List<PaymentDelaySlab> slabs =
                slabRepository
                        .findByCommunityIdOrderByDelayDaysAsc(
                                communityId
                        );


        if (slabs.isEmpty()) {
            return invoice;
        }


        /*
         * Find the highest slab whose
         * threshold has been crossed.
         *
         * Example:
         *
         * 15 -> ₹50
         * 30 -> ₹100
         * 45 -> ₹150
         *
         * At 32 days => ₹100
         */
        PaymentDelaySlab applicableSlab =
                slabs.stream()
                        .filter(slab ->
                                slab.getDelayDays() > 0 &&
                                        delayDays >=
                                                slab.getDelayDays()
                        )
                        .max(
                                Comparator.comparing(
                                        PaymentDelaySlab::getDelayDays
                                )
                        )
                        .orElse(null);


        BigDecimal lateFee =
                applicableSlab == null
                        ? BigDecimal.ZERO
                        : applicableSlab.getSurcharge();


        lateFee =
                lateFee.setScale(
                        2,
                        RoundingMode.HALF_UP
                );


        updateLateFeeItem(
                invoice,
                lateFee
        );


        /*
         * Create Payment Delay / Late Fee notification
         * only when a late fee is applicable.
         */


        if (lateFee.compareTo(BigDecimal.ZERO) > 0 &&
                applicableSlab != null) {

            Long userId =
                    invoice.getUser().getId();

            int slabDelayDays =
                    applicableSlab.getDelayDays();

            String message =
                    "Your water bill payment is overdue by "
                            + slabDelayDays
                            + " days. A late fee of ₹"
                            + lateFee.setScale(
                            2,
                            RoundingMode.HALF_UP
                    )
                            + " has been added to your bill. "
                            + "Please make the payment to avoid further late fees.";

            boolean alreadySent =
                    notificationRepository
                            .existsByUserIdAndNotificationTypeAndMessage(
                                    userId,
                                    "PAYMENT_DELAY",
                                    message
                            );

            if (!alreadySent) {

                notificationService.createNotification(
                        invoice.getBillingCycle().getCommunity(),
                        invoice.getUser(),
                        "PAYMENT_DELAY",
                        "Payment Delay / Late Fee",
                        message,
                        "WARNING"
                );

                try {

                    String residentName =
                            invoice.getUser().getFullName();

                    String billingCycleName =
                            invoice.getBillingCycle().getCycleName();

                    String invoiceNumber =
                            invoice.getInvoiceNumber();

                    String totalAmount =
                            invoice.getTotalAmount()
                                    .setScale(
                                            2,
                                            RoundingMode.HALF_UP
                                    )
                                    .toPlainString();

                    String dueDate =
                            invoice.getDueDate().toString();

                    String delayDaysText =
                            String.valueOf(slabDelayDays);

                    String lateFeeAmount =
                            lateFee.setScale(
                                            2,
                                            RoundingMode.HALF_UP
                                    )
                                    .toPlainString();

                    String status =
                            invoice.getStatus();

                    String communityName =
                            invoice.getBillingCycle()
                                    .getCommunity()
                                    .getCommunityName();

                    emailService.sendPaymentDelayLateFeeEmail(
                            invoice.getUser().getEmail(),
                            residentName,
                            billingCycleName,
                            invoiceNumber,
                            totalAmount,
                            dueDate,
                            delayDaysText,
                            lateFeeAmount,
                            status,
                            communityName
                    );

                    System.out.println(
                            "Payment delay / late fee email sent successfully to "
                                    + invoice.getUser().getEmail()
                    );

                } catch (Exception e) {

                    System.err.println(
                            "Unable to send payment delay / late fee email to "
                                    + invoice.getUser().getEmail()
                                    + ": "
                                    + e.getMessage()
                    );
                }
            }
        }


        return invoice;
    }


    // ============================================================
    // APPLY TO ALL OVERDUE INVOICES
    // ============================================================

    @Transactional
    public int applyLateFeesForAllInvoices() {

        List<Invoice> invoices =
                invoiceRepository.findAll();

        int updated = 0;

        for (Invoice invoice : invoices) {

            try {

                BigDecimal oldTotal =
                        invoice.getTotalAmount();

                Invoice updatedInvoice =
                        applyLateFee(
                                invoice.getId()
                        );

                if (updatedInvoice.getTotalAmount()
                        .compareTo(oldTotal) != 0) {

                    updated++;
                }

            } catch (Exception ignored) {

                /*
                 * One invalid invoice should not stop
                 * late-fee processing for other invoices.
                 */
            }
        }

        return updated;
    }

// ============================================================
// SEND BILL DUE REMINDERS
// ============================================================

    @Transactional
    public int sendBillDueReminders() {

        List<Invoice> invoices =
                invoiceRepository.findAll();

        LocalDate today =
                LocalDate.now();

        int remindersSent = 0;

        for (Invoice invoice : invoices) {

            try {

                if (invoice.getDueDate() == null) {
                    continue;
                }

                // -------------------------------------------------
                // ONLY UNPAID / PARTIAL INVOICES
                // -------------------------------------------------

                if ("PAID".equalsIgnoreCase(
                        invoice.getStatus()
                )) {
                    continue;
                }


                // -------------------------------------------------
                // CHECK ACTUAL PAID AMOUNT
                // -------------------------------------------------

                BigDecimal paidAmount =
                        getPaidAmount(invoice.getId());

                BigDecimal totalAmount =
                        invoice.getTotalAmount() == null
                                ? BigDecimal.ZERO
                                : invoice.getTotalAmount();


                if (paidAmount.compareTo(
                        totalAmount
                ) >= 0) {

                    continue;
                }


                // -------------------------------------------------
// REMINDER = 3 DAYS BEFORE DUE DATE
// -------------------------------------------------

                LocalDate reminderDate =
                        invoice.getDueDate().minusDays(3);

                if (!today.equals(reminderDate)) {
                    continue;
                }

                // -------------------------------------------------
                // USER / COMMUNITY VALIDATION
                // -------------------------------------------------

                if (invoice.getUser() == null ||
                        invoice.getBillingCycle() == null ||
                        invoice.getBillingCycle().getCommunity() == null) {

                    continue;
                }


                Long userId =
                        invoice.getUser().getId();


                // -------------------------------------------------
                // CREATE MESSAGE
                // -------------------------------------------------

                String message =
                        "Your water bill of ₹"
                                + totalAmount.setScale(
                                2,
                                RoundingMode.HALF_UP
                        )
                                + " is due on "
                                + invoice.getDueDate()
                                + ". Please make the payment before the due date.";


                // -------------------------------------------------
                // PREVENT DUPLICATE NOTIFICATION
                // -------------------------------------------------

                boolean alreadySent =
                        notificationRepository
                                .existsByUserIdAndNotificationTypeAndMessage(
                                        userId,
                                        "BILL_DUE_REMINDER",
                                        message
                                );


                if (alreadySent) {
                    continue;
                }


                // -------------------------------------------------
                // CREATE NOTIFICATION
                // -------------------------------------------------

                notificationService.createNotification(
                        invoice.getBillingCycle().getCommunity(),
                        invoice.getUser(),
                        "BILL_DUE_REMINDER",
                        "Bill Due Reminder",
                        message,
                        "WARNING"
                );

                try {

                    String residentName =
                            invoice.getUser().getFullName();

                    String billingCycleName =
                            invoice.getBillingCycle().getCycleName();

                    String formattedAmount =
                            totalAmount
                                    .setScale(
                                            2,
                                            RoundingMode.HALF_UP
                                    )
                                    .toPlainString();

                    String dueDate =
                            invoice.getDueDate().toString();

                    String status =
                            invoice.getStatus();

                    String communityName =
                            invoice.getBillingCycle()
                                    .getCommunity()
                                    .getCommunityName();

                    emailService.sendBillDueReminderEmail(
                            invoice.getUser().getEmail(),
                            residentName,
                            billingCycleName,
                            formattedAmount,
                            dueDate,
                            status,
                            communityName
                    );

                    System.out.println(
                            "Bill due reminder email sent successfully to "
                                    + invoice.getUser().getEmail()
                    );

                } catch (Exception e) {

                    System.err.println(
                            "Unable to send bill due reminder email to "
                                    + invoice.getUser().getEmail()
                                    + ": "
                                    + e.getMessage()
                    );
                }

                remindersSent++;
            } catch (Exception e) {

                e.printStackTrace();
            }

        }

        return remindersSent;
    }



    // ============================================================
    // UPDATE LATE FEE ITEM
    // ============================================================

    private void updateLateFeeItem(
            Invoice invoice,
            BigDecimal lateFee
    ) {

        List<InvoiceItem> items =
                invoiceItemRepository
                        .findByInvoiceIdOrderByIdAsc(
                                invoice.getId()
                        );


        InvoiceItem lateFeeItem =
                items.stream()
                        .filter(item ->
                                "LATE_FEE".equalsIgnoreCase(
                                        item.getItemType()
                                )
                        )
                        .findFirst()
                        .orElse(null);


        /*
         * Existing late fee amount.
         */
        BigDecimal existingLateFee =
                lateFeeItem == null
                        ? BigDecimal.ZERO
                        : lateFeeItem.getAmount();


        existingLateFee =
                existingLateFee.setScale(
                        2,
                        RoundingMode.HALF_UP
                );


        /*
         * Base invoice amount excludes the
         * currently applied late fee.
         */
        BigDecimal baseAmount =
                invoice.getTotalAmount()
                        .subtract(existingLateFee)
                        .setScale(
                                2,
                                RoundingMode.HALF_UP
                        );


        BigDecimal newTotal =
                baseAmount
                        .add(lateFee)
                        .setScale(
                                2,
                                RoundingMode.HALF_UP
                        );


        invoice.setTotalAmount(
                newTotal
        );


        if (lateFee.compareTo(
                BigDecimal.ZERO
        ) > 0) {

            if (lateFeeItem == null) {

                lateFeeItem =
                        new InvoiceItem();

                lateFeeItem.setInvoice(
                        invoice
                );

                lateFeeItem.setItemType(
                        "LATE_FEE"
                );

                lateFeeItem.setDescription(
                        "Late Payment Fee"
                );

            }

            lateFeeItem.setQuantity(
                    BigDecimal.ONE
            );

            lateFeeItem.setRate(
                    lateFee
            );

            lateFeeItem.setAmount(
                    lateFee
            );

            invoiceItemRepository.save(
                    lateFeeItem
            );

        } else if (lateFeeItem != null) {

            invoiceItemRepository.delete(
                    lateFeeItem
            );
        }


        invoiceRepository.save(invoice);


        /*
         * Keep invoice status consistent.
         */
        BigDecimal paid =
                getPaidAmount(invoice.getId());

        if (paid.compareTo(
                invoice.getTotalAmount()
        ) >= 0) {

            invoice.setStatus("PAID");

        } else {

            invoice.setStatus("UNPAID");
            invoice.setPaidAt(null);
        }

        invoiceRepository.save(invoice);
    }


    // ============================================================
    // PAID AMOUNT
    // ============================================================

    private BigDecimal getPaidAmount(
            Long invoiceId
    ) {

        List<Payment> payments =
                paymentRepository
                        .findByInvoiceIdOrderByPaymentDateDesc(
                                invoiceId
                        );

        return payments.stream()
                .map(Payment::getAmount)
                .reduce(
                        BigDecimal.ZERO,
                        BigDecimal::add
                );
    }
}