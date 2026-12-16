package com.wm.wm.controller;

import com.wm.wm.service.RazorpayService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/razorpay")
@CrossOrigin(origins = "http://localhost:5173")
public class RazorpayController {

    private final RazorpayService razorpayService;

    public RazorpayController(
            RazorpayService razorpayService
    ) {
        this.razorpayService = razorpayService;
    }

    // =========================================================
    // CREATE RAZORPAY ORDER
    // =========================================================
    @PostMapping("/order")
    public ResponseEntity<?> createOrder(
            @RequestParam Long userId,
            @RequestParam Long invoiceId
    ) {
        try {

            return ResponseEntity.ok(
                    razorpayService.createOrder(
                            userId,
                            invoiceId
                    )
            );

        } catch (RuntimeException e) {

            return ResponseEntity
                    .badRequest()
                    .body(
                            Map.of(
                                    "message",
                                    e.getMessage()
                            )
                    );
        }
    }

    // =========================================================
    // VERIFY RAZORPAY PAYMENT
    // =========================================================

    @PostMapping("/verify")
    public ResponseEntity<Map<String, Object>> verifyPayment(
            @RequestBody Map<String, Object> request
    ) {

        if (request == null) {
            throw new RuntimeException(
                    "Payment verification request is required"
            );
        }

        if (request.get("userId") == null) {
            throw new RuntimeException(
                    "User ID is required"
            );
        }

        if (request.get("invoiceId") == null) {
            throw new RuntimeException(
                    "Invoice ID is required"
            );
        }

        if (request.get("razorpayOrderId") == null) {
            throw new RuntimeException(
                    "Razorpay order ID is required"
            );
        }

        if (request.get("razorpayPaymentId") == null) {
            throw new RuntimeException(
                    "Razorpay payment ID is required"
            );
        }

        if (request.get("razorpaySignature") == null) {
            throw new RuntimeException(
                    "Razorpay signature is required"
            );
        }

        Long userId =
                Long.valueOf(
                        request.get("userId").toString()
                );

        Long invoiceId =
                Long.valueOf(
                        request.get("invoiceId").toString()
                );

        String razorpayOrderId =
                request.get("razorpayOrderId").toString();

        String razorpayPaymentId =
                request.get("razorpayPaymentId").toString();

        String razorpaySignature =
                request.get("razorpaySignature").toString();

        return ResponseEntity.ok(
                razorpayService.verifyPayment(
                        userId,
                        invoiceId,
                        razorpayOrderId,
                        razorpayPaymentId,
                        razorpaySignature
                )
        );
    }
}