package com.wm.wm.controller;

import com.wm.wm.dto.PaymentRequest;
import com.wm.wm.entity.Payment;
import com.wm.wm.service.PaymentService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/payments")
@CrossOrigin(origins = "http://localhost:5173")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(
            PaymentService paymentService
    ) {
        this.paymentService =
                paymentService;
    }


    // ============================================================
    // CREATE PAYMENT
    // ============================================================

    @PostMapping
    public ResponseEntity<?> createPayment(
            @RequestBody PaymentRequest request
    ) {

        try {

            return ResponseEntity.ok(
                    paymentService.createPayment(
                            request
                    )
            );

        } catch (RuntimeException e) {

            return handleException(e);
        }
    }


    // ============================================================
    // GET ALL PAYMENTS FOR COMMUNITY
    // ============================================================

    @GetMapping
    public ResponseEntity<?> getCommunityPayments(
            @RequestParam Long communityId
    ) {

        try {

            return ResponseEntity.ok(
                    paymentService.getCommunityPayments(
                            communityId
                    )
            );

        } catch (RuntimeException e) {

            return handleException(e);
        }
    }


    // ============================================================
    // GET PAYMENTS FOR INVOICE
    // ============================================================

    @GetMapping("/invoice/{invoiceId}")
    public ResponseEntity<?> getInvoicePayments(
            @PathVariable Long invoiceId,
            @RequestParam Long communityId
    ) {

        try {

            return ResponseEntity.ok(
                    paymentService.getInvoicePayments(
                            communityId,
                            invoiceId
                    )
            );

        } catch (RuntimeException e) {

            return handleException(e);
        }
    }


    // ============================================================
    // GET PAYMENTS FOR RESIDENT
    // ============================================================

    @GetMapping("/resident/{userId}")
    public ResponseEntity<?> getResidentPayments(
            @PathVariable Long userId,
            @RequestParam Long communityId
    ) {

        try {

            return ResponseEntity.ok(
                    paymentService.getResidentPayments(
                            communityId,
                            userId
                    )
            );

        } catch (RuntimeException e) {

            return handleException(e);
        }
    }


    // ============================================================
    // EXCEPTION HANDLER
    // ============================================================

    private ResponseEntity<?> handleException(
            RuntimeException e
    ) {

        String message =
                e.getMessage();


        if (message != null &&
                (
                        message.contains(
                                "not authorized"
                        )
                                ||
                                message.contains(
                                        "Only community admins"
                                )
                                ||
                                message.contains(
                                        "cannot access another community"
                                )
                                ||
                                message.contains(
                                        "another resident"
                                )
                )) {

            return ResponseEntity
                    .status(
                            HttpStatus.FORBIDDEN
                    )
                    .body(
                            Map.of(
                                    "message",
                                    message
                            )
                    );
        }


        return ResponseEntity
                .status(
                        HttpStatus.BAD_REQUEST
                )
                .body(
                        Map.of(
                                "message",
                                message != null
                                        ? message
                                        : "Payment operation failed"
                        )
                );
    }
}