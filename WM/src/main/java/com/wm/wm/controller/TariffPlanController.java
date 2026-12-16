package com.wm.wm.controller;

import com.wm.wm.dto.TariffPlanRequest;
import com.wm.wm.entity.TariffPlan;
import com.wm.wm.service.TariffPlanService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/tariff-plans")
@CrossOrigin(origins = "http://localhost:5173")
public class TariffPlanController {

    private final TariffPlanService tariffPlanService;

    public TariffPlanController(
            TariffPlanService tariffPlanService
    ) {
        this.tariffPlanService =
                tariffPlanService;
    }


    // =====================================================
    // CREATE
    // =====================================================

    @PostMapping
    public ResponseEntity<?> createPlan(
            @RequestBody TariffPlanRequest request
    ) {

        try {

            return ResponseEntity.ok(
                    tariffPlanService.createPlan(
                            request
                    )
            );

        } catch (RuntimeException e) {

            return handleException(e);
        }
    }


    // =====================================================
    // GET ALL
    // =====================================================

    @GetMapping
    public ResponseEntity<?> getPlans(
            @RequestParam Long communityId
    ) {

        try {

            return ResponseEntity.ok(
                    tariffPlanService.getPlans(
                            communityId
                    )
            );

        } catch (RuntimeException e) {

            return handleException(e);
        }
    }


    // =====================================================
    // GET ONE
    // =====================================================

    @GetMapping("/{planId}")
    public ResponseEntity<?> getPlan(
            @PathVariable Long planId,
            @RequestParam Long communityId
    ) {

        try {

            return ResponseEntity.ok(
                    tariffPlanService.getPlan(
                            communityId,
                            planId
                    )
            );

        } catch (RuntimeException e) {

            return handleException(e);
        }
    }


    // =====================================================
    // UPDATE
    // =====================================================

    @PutMapping("/{planId}")
    public ResponseEntity<?> updatePlan(
            @PathVariable Long planId,
            @RequestParam Long communityId,
            @RequestBody TariffPlanRequest request
    ) {

        try {

            return ResponseEntity.ok(
                    tariffPlanService.updatePlan(
                            communityId,
                            planId,
                            request
                    )
            );

        } catch (RuntimeException e) {

            return handleException(e);
        }
    }


    // =====================================================
    // ACTIVATE
    // =====================================================

    @PutMapping("/{planId}/activate")
    public ResponseEntity<?> activatePlan(
            @PathVariable Long planId,
            @RequestParam Long communityId
    ) {

        try {

            return ResponseEntity.ok(
                    tariffPlanService.activatePlan(
                            communityId,
                            planId
                    )
            );

        } catch (RuntimeException e) {

            return handleException(e);
        }
    }


    // =====================================================
    // DEACTIVATE
    // =====================================================

    @PutMapping("/{planId}/deactivate")
    public ResponseEntity<?> deactivatePlan(
            @PathVariable Long planId,
            @RequestParam Long communityId
    ) {

        try {

            return ResponseEntity.ok(
                    tariffPlanService.deactivatePlan(
                            communityId,
                            planId
                    )
            );

        } catch (RuntimeException e) {

            return handleException(e);
        }
    }


    // =====================================================
    // DELETE PLAN
    // =====================================================

    @DeleteMapping("/{planId}")
    public ResponseEntity<?> deletePlan(
            @PathVariable Long planId,
            @RequestParam Long communityId
    ) {

        try {

            tariffPlanService.deletePlan(
                    communityId,
                    planId
            );

            return ResponseEntity
                    .noContent()
                    .build();

        } catch (RuntimeException e) {

            return handleException(e);
        }
    }


    // =====================================================
    // EXCEPTION HANDLER
    // =====================================================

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
                                        : "Tariff plan operation failed"
                        )
                );
    }
}