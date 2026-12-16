package com.wm.wm.controller;

import com.wm.wm.dto.CostDistributionRequest;
import com.wm.wm.entity.CostDistribution;
import com.wm.wm.service.CostDistributionService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/cost-distributions")
@CrossOrigin(origins = "http://localhost:5173")
public class CostDistributionController {

    private final CostDistributionService costDistributionService;

    public CostDistributionController(
            CostDistributionService costDistributionService
    ) {
        this.costDistributionService =
                costDistributionService;
    }


    // =====================================================
    // GENERATE COST DISTRIBUTION
    // =====================================================

    @PostMapping("/generate")
    public ResponseEntity<?> generateDistribution(
            @RequestBody CostDistributionRequest request
    ) {

        try {

            List<CostDistribution> result =
                    costDistributionService
                            .generateDistribution(
                                    request
                            );

            return ResponseEntity.ok(result);

        } catch (RuntimeException e) {

            return handleException(e);
        }
    }


    // =====================================================
    // GET COST DISTRIBUTION
    // =====================================================

    @GetMapping
    public ResponseEntity<?> getDistribution(
            @RequestParam Long communityId,
            @RequestParam Long billingCycleId
    ) {

        try {

            List<CostDistribution> result =
                    costDistributionService
                            .getDistribution(
                                    communityId,
                                    billingCycleId
                            );

            return ResponseEntity.ok(result);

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
                (
                        message.contains(
                                "Only community admins"
                        )
                                ||
                                message.contains(
                                        "cannot access another community"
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
                                        : "Cost distribution operation failed"
                        )
                );
    }
}