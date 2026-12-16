package com.wm.wm.service;

import com.wm.wm.dto.PaymentRequest;
import com.wm.wm.entity.Invoice;
import com.wm.wm.entity.Payment;
import com.wm.wm.entity.User;
import com.wm.wm.repository.InvoiceRepository;
import com.wm.wm.repository.PaymentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final InvoiceRepository invoiceRepository;
    private final AuthenticationService authenticationService;

    public PaymentService(
            PaymentRepository paymentRepository,
            InvoiceRepository invoiceRepository,
            AuthenticationService authenticationService
    ) {
        this.paymentRepository = paymentRepository;
        this.invoiceRepository = invoiceRepository;
        this.authenticationService = authenticationService;
    }

    // =========================================================
    // CREATE PAYMENT
    // =========================================================

    @Transactional
    public Payment createPayment(PaymentRequest request) {

        validatePaymentRequest(request);

        User currentUser =
                authenticationService.getCurrentUser();

        String role = currentUser.getRole();

        boolean isAdmin =
                "ADMIN".equalsIgnoreCase(role) ||
                        "COMMUNITY_ADMIN".equalsIgnoreCase(role) ||
                        "MAIN_ADMIN".equalsIgnoreCase(role);

        boolean isResident =
                "RESIDENT".equalsIgnoreCase(role);

        if (!isAdmin && !isResident) {
            throw new RuntimeException(
                    "You are not authorized to make payments"
            );
        }

        Long currentCommunityId =
                authenticationService.getCurrentCommunityId();

        if (currentCommunityId == null) {
            throw new RuntimeException(
                    "User is not associated with a community"
            );
        }

        if (!currentCommunityId.equals(request.getCommunityId())) {
            throw new RuntimeException(
                    "You cannot access another community's payments"
            );
        }

        Invoice invoice =
                invoiceRepository
                        .findByIdAndBillingCycleCommunityId(
                                request.getInvoiceId(),
                                request.getCommunityId()
                        )
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Invoice not found for this community"
                                )
                        );

        // ---------------------------------------------------------
        // Resident can pay only their own invoice
        // ---------------------------------------------------------

        if (isResident) {

            if (invoice.getUser() == null ||
                    invoice.getUser().getId() == null ||
                    !invoice.getUser()
                            .getId()
                            .equals(currentUser.getId())) {

                throw new RuntimeException(
                        "You are not authorized to pay this invoice"
                );
            }
        }

        // ---------------------------------------------------------
        // Invoice status validation
        // ---------------------------------------------------------

        if ("PAID".equalsIgnoreCase(invoice.getStatus())) {
            throw new RuntimeException(
                    "Invoice is already paid"
            );
        }

        if (invoice.getBillingCycle() != null &&
                "ARCHIVED".equalsIgnoreCase(
                        invoice.getBillingCycle().getStatus()
                )) {

            throw new RuntimeException(
                    "Cannot make payment for an archived billing cycle"
            );
        }

        BigDecimal invoiceAmount =
                invoice.getTotalAmount();

        if (invoiceAmount == null ||
                invoiceAmount.compareTo(BigDecimal.ZERO) <= 0) {

            throw new RuntimeException(
                    "Invalid invoice amount"
            );
        }

        // ---------------------------------------------------------
        // Existing successful payments
        // ---------------------------------------------------------

        List<Payment> existingPayments =
                paymentRepository
                        .findByInvoiceIdOrderByPaymentDateDesc(
                                invoice.getId()
                        );

        BigDecimal alreadyPaid =
                existingPayments.stream()
                        .map(Payment::getAmount)
                        .filter(amount ->
                                amount != null &&
                                        amount.compareTo(
                                                BigDecimal.ZERO
                                        ) > 0
                        )
                        .reduce(
                                BigDecimal.ZERO,
                                BigDecimal::add
                        );

        // ---------------------------------------------------------
        // Partial payment is NOT allowed
        // ---------------------------------------------------------

        if (alreadyPaid.compareTo(BigDecimal.ZERO) > 0) {

            throw new RuntimeException(
                    "Invoice already has a payment. " +
                            "Partial payments are not allowed."
            );
        }

        // ---------------------------------------------------------
        // Payment must equal the complete invoice amount
        // ---------------------------------------------------------

        if (request.getAmount().compareTo(invoiceAmount) != 0) {

            throw new RuntimeException(
                    "Payment amount must be exactly the invoice amount: "
                            + invoiceAmount
            );
        }

        // ---------------------------------------------------------
        // Create payment
        // ---------------------------------------------------------

        Payment payment = new Payment();

        payment.setInvoice(invoice);
        payment.setAmount(
                invoiceAmount.setScale(
                        2,
                        java.math.RoundingMode.HALF_UP
                )
        );
        payment.setPaymentMethod(
                request.getPaymentMethod()
                        .trim()
                        .toUpperCase()
        );
        payment.setReferenceNumber(
                request.getReferenceNumber()
        );
        payment.setNotes(
                request.getNotes()
        );
        payment.setPaymentDate(
                LocalDateTime.now()
        );

        Payment savedPayment =
                paymentRepository.save(payment);

        // ---------------------------------------------------------
        // Full payment → PAID
        // ---------------------------------------------------------

        invoice.setStatus("PAID");
        invoice.setPaidAt(LocalDateTime.now());

        invoiceRepository.save(invoice);

        return savedPayment;
    }


    // =========================================================
    // GET COMMUNITY PAYMENTS
    // =========================================================

    public List<Payment> getCommunityPayments(
            Long communityId
    ) {

        if (communityId == null) {
            throw new RuntimeException(
                    "Community ID is required"
            );
        }

        User currentUser =
                authenticationService.getCurrentUser();

        String role = currentUser.getRole();

        boolean isAdmin =
                "ADMIN".equalsIgnoreCase(role) ||
                        "COMMUNITY_ADMIN".equalsIgnoreCase(role) ||
                        "MAIN_ADMIN".equalsIgnoreCase(role);

        if (!isAdmin) {
            throw new RuntimeException(
                    "Only community admins can view community payments"
            );
        }

        validateCommunityAccess(communityId);

        return paymentRepository
                .findByInvoiceBillingCycleCommunityIdOrderByPaymentDateDesc(
                        communityId
                );
    }


    // =========================================================
    // GET INVOICE PAYMENTS
    // =========================================================

    public List<Payment> getInvoicePayments(
            Long communityId,
            Long invoiceId
    ) {

        if (communityId == null) {
            throw new RuntimeException(
                    "Community ID is required"
            );
        }

        if (invoiceId == null) {
            throw new RuntimeException(
                    "Invoice ID is required"
            );
        }

        User currentUser =
                authenticationService.getCurrentUser();

        String role = currentUser.getRole();

        boolean isAdmin =
                "ADMIN".equalsIgnoreCase(role) ||
                        "COMMUNITY_ADMIN".equalsIgnoreCase(role) ||
                        "MAIN_ADMIN".equalsIgnoreCase(role);

        boolean isResident =
                "RESIDENT".equalsIgnoreCase(role);

        if (!isAdmin && !isResident) {
            throw new RuntimeException(
                    "You are not authorized to view payments"
            );
        }

        validateCommunityAccess(communityId);

        Invoice invoice =
                invoiceRepository
                        .findByIdAndBillingCycleCommunityId(
                                invoiceId,
                                communityId
                        )
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Invoice not found for this community"
                                )
                        );

        // Resident can view only their own invoice payments
        if (isResident) {

            if (invoice.getUser() == null ||
                    invoice.getUser().getId() == null ||
                    !invoice.getUser()
                            .getId()
                            .equals(currentUser.getId())) {

                throw new RuntimeException(
                        "You are not authorized to view this invoice's payments"
                );
            }
        }

        return paymentRepository
                .findByInvoiceIdOrderByPaymentDateDesc(
                        invoiceId
                );
    }


    // =========================================================
    // GET RESIDENT PAYMENTS
    // =========================================================

    public List<Payment> getResidentPayments(
            Long communityId,
            Long userId
    ) {

        if (communityId == null) {
            throw new RuntimeException(
                    "Community ID is required"
            );
        }

        if (userId == null) {
            throw new RuntimeException(
                    "User ID is required"
            );
        }

        User currentUser =
                authenticationService.getCurrentUser();

        String role = currentUser.getRole();

        boolean isAdmin =
                "ADMIN".equalsIgnoreCase(role) ||
                        "COMMUNITY_ADMIN".equalsIgnoreCase(role) ||
                        "MAIN_ADMIN".equalsIgnoreCase(role);

        boolean isResident =
                "RESIDENT".equalsIgnoreCase(role);

        if (!isAdmin && !isResident) {
            throw new RuntimeException(
                    "You are not authorized to view payments"
            );
        }

        validateCommunityAccess(communityId);

        // Resident can view only their own payments
        if (isResident &&
                !currentUser.getId().equals(userId)) {

            throw new RuntimeException(
                    "You cannot access another resident's payments"
            );
        }

        return paymentRepository
                .findByInvoiceBillingCycleCommunityIdAndInvoiceUserIdOrderByPaymentDateDesc(
                        communityId,
                        userId
                );
    }


    // =========================================================
    // COMMUNITY ACCESS VALIDATION
    // =========================================================

    private void validateCommunityAccess(
            Long requestedCommunityId
    ) {

        Long currentCommunityId =
                authenticationService.getCurrentCommunityId();

        if (currentCommunityId == null) {
            throw new RuntimeException(
                    "User is not associated with a community"
            );
        }

        if (!currentCommunityId.equals(requestedCommunityId)) {
            throw new RuntimeException(
                    "You cannot access another community's payments"
            );
        }
    }


    // =========================================================
    // REQUEST VALIDATION
    // =========================================================

    private void validatePaymentRequest(
            PaymentRequest request
    ) {

        if (request == null) {
            throw new RuntimeException(
                    "Payment request is required"
            );
        }

        if (request.getCommunityId() == null) {
            throw new RuntimeException(
                    "Community ID is required"
            );
        }

        if (request.getInvoiceId() == null) {
            throw new RuntimeException(
                    "Invoice ID is required"
            );
        }

        if (request.getAmount() == null) {
            throw new RuntimeException(
                    "Payment amount is required"
            );
        }

        if (request.getAmount()
                .compareTo(BigDecimal.ZERO) <= 0) {

            throw new RuntimeException(
                    "Payment amount must be greater than zero"
            );
        }

        if (request.getPaymentMethod() == null ||
                request.getPaymentMethod().isBlank()) {

            throw new RuntimeException(
                    "Payment method is required"
            );
        }

        String paymentMethod =
                request.getPaymentMethod()
                        .trim()
                        .toUpperCase();

        if (!paymentMethod.equals("CASH") &&
                !paymentMethod.equals("UPI") &&
                !paymentMethod.equals("BANK_TRANSFER") &&
                !paymentMethod.equals("CARD") &&
                !paymentMethod.equals("RAZORPAY")) {

            throw new RuntimeException(
                    "Invalid payment method"
            );
        }
    }
}