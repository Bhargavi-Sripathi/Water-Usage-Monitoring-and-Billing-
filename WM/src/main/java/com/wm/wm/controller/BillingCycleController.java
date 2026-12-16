package com.wm.wm.controller;

import com.wm.wm.dto.BillingCycleRequest;
import com.wm.wm.entity.BillingCycle;
import com.wm.wm.service.BillingCycleService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/billing-cycles")
@CrossOrigin(origins = "http://localhost:5173")
public class BillingCycleController {

    private final BillingCycleService billingCycleService;

    public BillingCycleController(
            BillingCycleService billingCycleService
    ) {
        this.billingCycleService =
                billingCycleService;
    }


    // Create billing cycle
    @PostMapping
    public ResponseEntity<?> createCycle(
            @RequestBody BillingCycleRequest request
    ) {

        try {

            return ResponseEntity.ok(
                    billingCycleService.createCycle(
                            request
                    )
            );

        } catch (RuntimeException e) {

            return handleException(e);
        }
    }


    // Get all cycles for community
    @GetMapping
    public ResponseEntity<?> getCycles(
            @RequestParam Long communityId
    ) {

        try {

            return ResponseEntity.ok(
                    billingCycleService.getCycles(
                            communityId
                    )
            );

        } catch (RuntimeException e) {

            return handleException(e);
        }
    }


    // Get single cycle
    @GetMapping("/{cycleId}")
    public ResponseEntity<?> getCycle(
            @PathVariable Long cycleId,
            @RequestParam Long communityId
    ) {

        try {

            return ResponseEntity.ok(
                    billingCycleService.getCycle(
                            communityId,
                            cycleId
                    )
            );

        } catch (RuntimeException e) {

            return handleException(e);
        }
    }


    // Finalize cycle
    @PutMapping("/{cycleId}/finalize")
    public ResponseEntity<?> finalizeCycle(
            @PathVariable Long cycleId,
            @RequestParam Long communityId
    ) {

        try {

            return ResponseEntity.ok(
                    billingCycleService.finalizeCycle(
                            communityId,
                            cycleId
                    )
            );

        } catch (RuntimeException e) {

            return handleException(e);
        }
    }


    // Archive cycle
    @PutMapping("/{cycleId}/archive")
    public ResponseEntity<?> archiveCycle(
            @PathVariable Long cycleId,
            @RequestParam Long communityId
    ) {

        try {

            return ResponseEntity.ok(
                    billingCycleService.archiveCycle(
                            communityId,
                            cycleId
                    )
            );

        } catch (RuntimeException e) {

            return handleException(e);
        }
    }


    private ResponseEntity<?> handleException(
            RuntimeException e
    ) {

        String message =
                e.getMessage();

        if (message != null &&
                (message.contains(
                        "Only community admins"
                ) ||
                        message.contains(
                                "cannot access another community"
                        ))) {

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
                                        : "Billing cycle operation failed"
                        )
                );
    }
}