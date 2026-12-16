package com.wm.wm.controller;

import com.wm.wm.dto.PaymentDelaySlabRequest;
import com.wm.wm.entity.PaymentDelaySlab;
import com.wm.wm.service.PaymentDelaySlabService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/payment-delay-slabs")
@CrossOrigin(origins = "http://localhost:5173")
public class PaymentDelaySlabController {

    private final PaymentDelaySlabService paymentDelaySlabService;

    public PaymentDelaySlabController(
            PaymentDelaySlabService paymentDelaySlabService
    ) {
        this.paymentDelaySlabService = paymentDelaySlabService;
    }

    @GetMapping
    public ResponseEntity<List<PaymentDelaySlab>> getSlabs(
            @RequestParam Long communityId
    ) {
        return ResponseEntity.ok(
                paymentDelaySlabService.getSlabs(communityId)
        );
    }

    @PostMapping
    public ResponseEntity<List<PaymentDelaySlab>> saveSlabs(
            @RequestParam Long communityId,
            @RequestBody List<PaymentDelaySlabRequest> requests
    ) {
        return ResponseEntity.ok(
                paymentDelaySlabService.replaceSlabs(
                        communityId,
                        requests
                )
        );
    }
}