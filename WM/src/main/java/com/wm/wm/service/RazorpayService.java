package com.wm.wm.service;

import com.wm.wm.entity.Invoice;
import com.wm.wm.entity.Payment;
import com.wm.wm.entity.User;
import com.wm.wm.repository.InvoiceRepository;
import com.wm.wm.repository.PaymentRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class RazorpayService {

    private final InvoiceRepository invoiceRepository;
    private final PaymentRepository paymentRepository;
    private final AuthenticationService authenticationService;
    private final NotificationService notificationService;
    private final ResidentBillPdfService residentBillPdfService;
    private final EmailService emailService;

    @Value("${razorpay.key.id}")
    private String razorpayKeyId;

    @Value("${razorpay.key.secret}")
    private String razorpayKeySecret;

    public RazorpayService(
            InvoiceRepository invoiceRepository,
            PaymentRepository paymentRepository,
            AuthenticationService authenticationService,
            NotificationService notificationService,
            ResidentBillPdfService residentBillPdfService,
            EmailService emailService
    ) {
        this.invoiceRepository = invoiceRepository;
        this.paymentRepository = paymentRepository;
        this.authenticationService = authenticationService;
        this.notificationService = notificationService;
        this.residentBillPdfService = residentBillPdfService;
        this.emailService = emailService;
    }

    // =========================================================
    // RAZORPAY REST CLIENT
    // =========================================================

    private RestClient getRestClient() {

        if (razorpayKeyId == null ||
                razorpayKeyId.isBlank()) {

            throw new RuntimeException(
                    "Razorpay Key ID is not configured"
            );
        }

        if (razorpayKeySecret == null ||
                razorpayKeySecret.isBlank()) {

            throw new RuntimeException(
                    "Razorpay Key Secret is not configured"
            );
        }

        return RestClient.builder()
                .baseUrl("https://api.razorpay.com/v1")
                .defaultHeaders(headers ->
                        headers.setBasicAuth(
                                razorpayKeyId,
                                razorpayKeySecret
                        )
                )
                .build();
    }

    // =========================================================
    // CREATE RAZORPAY ORDER
    // =========================================================

    public Map<String, Object> createOrder(
            Long userId,
            Long invoiceId
    ) {

        if (userId == null) {
            throw new RuntimeException(
                    "User ID is required"
            );
        }

        if (invoiceId == null) {
            throw new RuntimeException(
                    "Invoice ID is required"
            );
        }

        User currentUser =
                authenticationService.getCurrentUser();

        if (!authenticationService.isResident()) {
            throw new RuntimeException(
                    "Only residents can create Razorpay orders"
            );
        }

        if (!currentUser.getId().equals(userId)) {
            throw new RuntimeException(
                    "You cannot create a payment order for another resident"
            );
        }

        Invoice invoice =
                invoiceRepository.findById(invoiceId)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Invoice not found"
                                )
                        );

        // ---------------------------------------------------------
        // Invoice owner validation
        // ---------------------------------------------------------

        if (invoice.getUser() == null ||
                !invoice.getUser()
                        .getId()
                        .equals(currentUser.getId())) {

            throw new RuntimeException(
                    "You are not authorized to pay this invoice"
            );
        }

        // ---------------------------------------------------------
        // Community validation
        // ---------------------------------------------------------

        Long currentCommunityId =
                authenticationService.getCurrentCommunityId();

        if (currentCommunityId == null) {
            throw new RuntimeException(
                    "Authenticated resident is not assigned to a community"
            );
        }

        if (invoice.getBillingCycle() == null ||
                invoice.getBillingCycle().getCommunity() == null) {

            throw new RuntimeException(
                    "Invoice community information is missing"
            );
        }

        Long invoiceCommunityId =
                invoice.getBillingCycle()
                        .getCommunity()
                        .getId();

        if (!currentCommunityId.equals(invoiceCommunityId)) {
            throw new RuntimeException(
                    "You cannot access another community's invoice"
            );
        }

        // ---------------------------------------------------------
        // Invoice status
        // ---------------------------------------------------------

        if ("PAID".equalsIgnoreCase(
                invoice.getStatus()
        )) {

            throw new RuntimeException(
                    "Invoice is already paid"
            );
        }

        if (invoice.getBillingCycle().getStatus() != null &&
                "ARCHIVED".equalsIgnoreCase(
                        invoice.getBillingCycle().getStatus()
                )) {

            throw new RuntimeException(
                    "Cannot pay an invoice from an archived billing cycle"
            );
        }

        // ---------------------------------------------------------
        // Invoice amount
        // ---------------------------------------------------------

        BigDecimal invoiceAmount =
                invoice.getTotalAmount();

        if (invoiceAmount == null ||
                invoiceAmount.compareTo(
                        BigDecimal.ZERO
                ) <= 0) {

            throw new RuntimeException(
                    "Invoice amount must be greater than zero"
            );
        }

        // ---------------------------------------------------------
        // Full payment only
        // ---------------------------------------------------------

        List<Payment> existingPayments =
                paymentRepository
                        .findByInvoiceIdOrderByPaymentDateDesc(
                                invoiceId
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

        if (alreadyPaid.compareTo(
                BigDecimal.ZERO
        ) > 0) {

            throw new RuntimeException(
                    "Invoice already has a payment. Partial payments are not allowed."
            );
        }

        // ---------------------------------------------------------
        // Amount in paise
        // ---------------------------------------------------------

        long amountInPaise =
                invoiceAmount
                        .multiply(
                                BigDecimal.valueOf(100)
                        )
                        .longValueExact();

        // ---------------------------------------------------------
        // Razorpay order request
        // ---------------------------------------------------------

        Map<String, Object> orderRequest =
                new HashMap<>();

        orderRequest.put(
                "amount",
                amountInPaise
        );

        orderRequest.put(
                "currency",
                "INR"
        );

        orderRequest.put(
                "receipt",
                invoice.getInvoiceNumber()
        );

        orderRequest.put(
                "payment_capture",
                1
        );

        Map<String, Object> razorpayResponse;

        try {

            razorpayResponse =
                    getRestClient()
                            .post()
                            .uri("/orders")
                            .contentType(
                                    MediaType.APPLICATION_JSON
                            )
                            .body(orderRequest)
                            .retrieve()
                            .body(Map.class);

        } catch (Exception e) {

            throw new RuntimeException(
                    "Unable to create Razorpay order: "
                            + e.getMessage()
            );
        }

        if (razorpayResponse == null) {
            throw new RuntimeException(
                    "Razorpay returned an empty order response"
            );
        }

        Object orderIdObject =
                razorpayResponse.get("id");

        if (orderIdObject == null) {
            throw new RuntimeException(
                    "Razorpay order ID was not returned"
            );
        }

        String razorpayOrderId =
                orderIdObject.toString();

        // ---------------------------------------------------------
        // Response
        // ---------------------------------------------------------

        Map<String, Object> response =
                new HashMap<>();

        response.put(
                "keyId",
                razorpayKeyId
        );

        response.put(
                "orderId",
                razorpayOrderId
        );

        response.put(
                "amount",
                amountInPaise
        );

        response.put(
                "currency",
                "INR"
        );

        response.put(
                "invoiceId",
                invoice.getId()
        );

        response.put(
                "invoiceNumber",
                invoice.getInvoiceNumber()
        );

        response.put(
                "amountToPay",
                invoiceAmount
        );

        response.put(
                "residentName",
                currentUser.getFullName()
        );

        response.put(
                "residentEmail",
                currentUser.getEmail()
        );

        return response;
    }

    // =========================================================
    // VERIFY RAZORPAY PAYMENT
    // =========================================================

    public Map<String, Object> verifyPayment(
            Long userId,
            Long invoiceId,
            String razorpayOrderId,
            String razorpayPaymentId,
            String razorpaySignature
    ) {

        if (userId == null) {
            throw new RuntimeException(
                    "User ID is required"
            );
        }

        if (invoiceId == null) {
            throw new RuntimeException(
                    "Invoice ID is required"
            );
        }

        if (razorpayOrderId == null ||
                razorpayOrderId.isBlank()) {

            throw new RuntimeException(
                    "Razorpay order ID is required"
            );
        }

        if (razorpayPaymentId == null ||
                razorpayPaymentId.isBlank()) {

            throw new RuntimeException(
                    "Razorpay payment ID is required"
            );
        }

        if (razorpaySignature == null ||
                razorpaySignature.isBlank()) {

            throw new RuntimeException(
                    "Razorpay signature is required"
            );
        }

        User currentUser =
                authenticationService.getCurrentUser();

        // ---------------------------------------------------------
        // Resident validation
        // ---------------------------------------------------------

        if (!authenticationService.isResident()) {
            throw new RuntimeException(
                    "Only residents can verify Razorpay payments"
            );
        }

        if (!currentUser.getId().equals(userId)) {
            throw new RuntimeException(
                    "You cannot verify a payment for another resident"
            );
        }

        // ---------------------------------------------------------
        // Load invoice
        // ---------------------------------------------------------

        Invoice invoice =
                invoiceRepository.findById(invoiceId)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Invoice not found"
                                )
                        );

        // ---------------------------------------------------------
        // Invoice owner
        // ---------------------------------------------------------

        if (invoice.getUser() == null ||
                !invoice.getUser()
                        .getId()
                        .equals(currentUser.getId())) {

            throw new RuntimeException(
                    "You are not authorized to pay this invoice"
            );
        }

        // ---------------------------------------------------------
        // Community validation
        // ---------------------------------------------------------

        Long currentCommunityId =
                authenticationService.getCurrentCommunityId();

        if (currentCommunityId == null) {
            throw new RuntimeException(
                    "Authenticated resident is not assigned to a community"
            );
        }

        if (invoice.getBillingCycle() == null ||
                invoice.getBillingCycle().getCommunity() == null) {

            throw new RuntimeException(
                    "Invoice community information is missing"
            );
        }

        Long invoiceCommunityId =
                invoice.getBillingCycle()
                        .getCommunity()
                        .getId();

        if (!currentCommunityId.equals(
                invoiceCommunityId
        )) {

            throw new RuntimeException(
                    "You cannot access another community's invoice"
            );
        }

        // ---------------------------------------------------------
        // Invoice status
        // ---------------------------------------------------------

        if ("PAID".equalsIgnoreCase(
                invoice.getStatus()
        )) {

            throw new RuntimeException(
                    "Invoice is already paid"
            );
        }

        if (invoice.getBillingCycle().getStatus() != null &&
                "ARCHIVED".equalsIgnoreCase(
                        invoice.getBillingCycle().getStatus()
                )) {

            throw new RuntimeException(
                    "Cannot pay an invoice from an archived billing cycle"
            );
        }

        // ---------------------------------------------------------
        // Duplicate Razorpay payment
        // ---------------------------------------------------------

        if (paymentRepository.existsByReferenceNumber(
                razorpayPaymentId
        )) {

            throw new RuntimeException(
                    "This Razorpay payment has already been recorded"
            );
        }

        // ---------------------------------------------------------
        // Signature verification
        // ---------------------------------------------------------

        String generatedSignature =
                generateSignature(
                        razorpayOrderId,
                        razorpayPaymentId
                );

        if (!generatedSignature.equals(
                razorpaySignature
        )) {

            throw new RuntimeException(
                    "Invalid Razorpay payment signature"
            );
        }

        // ---------------------------------------------------------
        // Invoice amount
        // ---------------------------------------------------------

        BigDecimal invoiceAmount =
                invoice.getTotalAmount();

        if (invoiceAmount == null ||
                invoiceAmount.compareTo(
                        BigDecimal.ZERO
                ) <= 0) {

            throw new RuntimeException(
                    "Invoice amount must be greater than zero"
            );
        }

        // ---------------------------------------------------------
        // Existing payment check
        // ---------------------------------------------------------

        List<Payment> existingPayments =
                paymentRepository
                        .findByInvoiceIdOrderByPaymentDateDesc(
                                invoiceId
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

        if (alreadyPaid.compareTo(
                BigDecimal.ZERO
        ) > 0) {

            throw new RuntimeException(
                    "Invoice already has a payment. Partial payments are not allowed."
            );
        }

        // ---------------------------------------------------------
        // Verify payment with Razorpay
        // ---------------------------------------------------------

        Map<String, Object> razorpayPayment;

        try {

            razorpayPayment =
                    getRestClient()
                            .get()
                            .uri(
                                    "/payments/{paymentId}",
                                    razorpayPaymentId
                            )
                            .retrieve()
                            .body(Map.class);

        } catch (Exception e) {

            throw new RuntimeException(
                    "Unable to verify Razorpay payment: "
                            + e.getMessage()
            );
        }

        if (razorpayPayment == null) {
            throw new RuntimeException(
                    "Razorpay payment details were not returned"
            );
        }

        // ---------------------------------------------------------
        // Order ID verification
        // ---------------------------------------------------------

        Object returnedOrderIdObject =
                razorpayPayment.get("order_id");

        if (returnedOrderIdObject == null) {
            throw new RuntimeException(
                    "Razorpay payment order ID is missing"
            );
        }

        String returnedOrderId =
                returnedOrderIdObject.toString();

        if (!razorpayOrderId.equals(
                returnedOrderId
        )) {

            throw new RuntimeException(
                    "Razorpay order ID mismatch"
            );
        }

        // ---------------------------------------------------------
        // Currency verification
        // ---------------------------------------------------------

        Object currencyObject =
                razorpayPayment.get("currency");

        String currency =
                currencyObject != null
                        ? currencyObject.toString()
                        : null;

        if (!"INR".equalsIgnoreCase(currency)) {
            throw new RuntimeException(
                    "Invalid payment currency"
            );
        }

        // ---------------------------------------------------------
        // Payment status verification
        // ---------------------------------------------------------

        Object statusObject =
                razorpayPayment.get("status");

        String paymentStatus =
                statusObject != null
                        ? statusObject.toString()
                        : null;

        if (!"captured".equalsIgnoreCase(
                paymentStatus
        )) {

            throw new RuntimeException(
                    "Razorpay payment is not captured"
            );
        }

        // ---------------------------------------------------------
        // Amount verification
        // ---------------------------------------------------------

        Object amountObject =
                razorpayPayment.get("amount");

        if (amountObject == null) {
            throw new RuntimeException(
                    "Razorpay payment amount is missing"
            );
        }

        long razorpayAmount =
                Long.parseLong(
                        amountObject.toString()
                );

        long expectedAmount =
                invoiceAmount
                        .multiply(
                                BigDecimal.valueOf(100)
                        )
                        .longValueExact();

        if (razorpayAmount != expectedAmount) {

            throw new RuntimeException(
                    "Razorpay payment amount does not match invoice amount"
            );
        }

        // ---------------------------------------------------------
        // Create Payment
        // ---------------------------------------------------------

        Payment payment =
                new Payment();

        payment.setInvoice(invoice);

        payment.setAmount(
                invoiceAmount.setScale(
                        2,
                        java.math.RoundingMode.HALF_UP
                )
        );

        payment.setPaymentMethod(
                "RAZORPAY"
        );

        payment.setReferenceNumber(
                razorpayPaymentId
        );

        payment.setNotes(
                "Razorpay Order ID: "
                        + razorpayOrderId
        );

        payment.setPaymentDate(
                LocalDateTime.now()
        );

        Payment savedPayment =
                paymentRepository.save(payment);

        // ---------------------------------------------------------
        // Update Invoice
        // ---------------------------------------------------------

        invoice.setStatus("PAID");

        invoice.setPaidAt(
                savedPayment.getPaymentDate()
        );

        invoiceRepository.save(invoice);

        // =========================================================
        // PAYMENT SUCCESS NOTIFICATION
        // =========================================================

        try {

            notificationService.createNotification(

                    invoice.getBillingCycle()
                            .getCommunity(),

                    currentUser,

                    "PAYMENT_SUCCESS",

                    "Payment Successful",

                    "Payment of INR "
                            + invoiceAmount
                            + " received successfully for invoice "
                            + invoice.getInvoiceNumber(),

                    "INFO"
            );

        } catch (Exception e) {

            System.out.println(
                    "Payment notification failed: "
                            + e.getMessage()
            );
        }

        // =========================================================
        // PAYMENT RECEIPT PDF
        // =========================================================

        byte[] receiptPdf = null;

        try {

            receiptPdf =
                    residentBillPdfService
                            .generatePaymentReceiptPdf(
                                    currentUser.getId(),
                                    invoice.getId(),
                                    savedPayment,
                                    BigDecimal.ZERO
                            );

        } catch (Exception e) {

            System.out.println(
                    "Payment receipt generation failed: "
                            + e.getMessage()
            );
        }

        // =========================================================
        // PAYMENT SUCCESS EMAIL
        // =========================================================

        if (receiptPdf != null) {

            try {

                emailService.sendPaymentSuccessEmail(

                        currentUser.getEmail(),

                        currentUser.getFullName(),

                        invoice.getInvoiceNumber(),

                        invoice.getBillingCycle() != null
                                ? invoice.getBillingCycle()
                                .getCycleName()
                                : "-",

                        savedPayment.getPaymentDate() != null
                                ? savedPayment
                                .getPaymentDate()
                                .toString()
                                : "-",

                        savedPayment.getAmount() != null
                                ? savedPayment
                                .getAmount()
                                .toString()
                                : "0.00",

                        savedPayment.getPaymentMethod(),

                        savedPayment.getReferenceNumber(),

                        "SUCCESSFUL",

                        "0.00",

                        invoice.getBillingCycle() != null
                                && invoice.getBillingCycle()
                                .getCommunity() != null
                                ? invoice.getBillingCycle()
                                .getCommunity()
                                .getCommunityName()
                                : "-",

                        receiptPdf
                );

            } catch (Exception e) {

                System.out.println(
                        "Payment success email failed: "
                                + e.getMessage()
                );
            }
        }

        // =========================================================
        // FINAL RESPONSE
        // =========================================================

        Map<String, Object> response =
                new HashMap<>();

        response.put(
                "success",
                true
        );

        response.put(
                "message",
                "Payment verified successfully"
        );

        response.put(
                "invoiceId",
                invoice.getId()
        );

        response.put(
                "invoiceNumber",
                invoice.getInvoiceNumber()
        );

        response.put(
                "paymentId",
                savedPayment.getId()
        );

        response.put(
                "razorpayPaymentId",
                razorpayPaymentId
        );

        response.put(
                "razorpayOrderId",
                razorpayOrderId
        );

        response.put(
                "amountPaid",
                savedPayment.getAmount()
        );

        response.put(
                "remainingAmount",
                BigDecimal.ZERO
        );

        response.put(
                "status",
                "PAID"
        );

        return response;
    }

    // =========================================================
    // GENERATE RAZORPAY SIGNATURE
    // =========================================================

    private String generateSignature(
            String orderId,
            String paymentId
    ) {

        try {

            String payload =
                    orderId
                            + "|"
                            + paymentId;

            Mac mac =
                    Mac.getInstance(
                            "HmacSHA256"
                    );

            SecretKeySpec secretKey =
                    new SecretKeySpec(
                            razorpayKeySecret
                                    .getBytes(
                                            StandardCharsets.UTF_8
                                    ),
                            "HmacSHA256"
                    );

            mac.init(secretKey);

            byte[] hash =
                    mac.doFinal(
                            payload.getBytes(
                                    StandardCharsets.UTF_8
                            )
                    );

            StringBuilder hex =
                    new StringBuilder();

            for (byte b : hash) {

                String hexValue =
                        Integer.toHexString(
                                0xff & b
                        );

                if (hexValue.length() == 1) {
                    hex.append('0');
                }

                hex.append(hexValue);
            }

            return hex.toString();

        } catch (Exception e) {

            throw new RuntimeException(
                    "Unable to generate Razorpay signature",
                    e
            );
        }
    }
}