package com.wm.wm.controller;

import com.wm.wm.dto.BulkWaterPurchaseRequest;
import com.wm.wm.entity.BulkWaterPurchase;
import com.wm.wm.service.BulkWaterPurchaseService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/bulk-water-purchases")
@CrossOrigin(origins = "http://localhost:5173")
public class BulkWaterPurchaseController {

    private final BulkWaterPurchaseService bulkWaterPurchaseService;

    public BulkWaterPurchaseController(
            BulkWaterPurchaseService bulkWaterPurchaseService
    ) {
        this.bulkWaterPurchaseService =
                bulkWaterPurchaseService;
    }


    // ============================================================
    // CREATE PURCHASE
    // ============================================================

    @PostMapping
    public ResponseEntity<BulkWaterPurchase> createPurchase(
            @RequestBody BulkWaterPurchaseRequest request
    ) {

        return ResponseEntity.ok(
                bulkWaterPurchaseService.createPurchase(
                        request
                )
        );
    }


    // ============================================================
    // GET ALL PURCHASES FOR COMMUNITY
    // ============================================================

    @GetMapping
    public ResponseEntity<List<BulkWaterPurchase>> getPurchases(
            @RequestParam Long communityId
    ) {

        return ResponseEntity.ok(
                bulkWaterPurchaseService.getPurchases(
                        communityId
                )
        );
    }


    // ============================================================
    // GET PURCHASES BY BILLING CYCLE
    // ============================================================

    @GetMapping("/cycle/{billingCycleId}")
    public ResponseEntity<List<BulkWaterPurchase>>
    getPurchasesByCycle(
            @PathVariable Long billingCycleId,
            @RequestParam Long communityId
    ) {

        return ResponseEntity.ok(
                bulkWaterPurchaseService
                        .getPurchasesByCycle(
                                communityId,
                                billingCycleId
                        )
        );
    }


    // ============================================================
    // GET SINGLE PURCHASE
    // ============================================================

    @GetMapping("/{purchaseId}")
    public ResponseEntity<BulkWaterPurchase> getPurchase(
            @PathVariable Long purchaseId,
            @RequestParam Long communityId
    ) {

        return ResponseEntity.ok(
                bulkWaterPurchaseService.getPurchase(
                        communityId,
                        purchaseId
                )
        );
    }


    // ============================================================
    // UPDATE PURCHASE
    // ============================================================

    @PutMapping("/{purchaseId}")
    public ResponseEntity<BulkWaterPurchase> updatePurchase(
            @PathVariable Long purchaseId,
            @RequestParam Long communityId,
            @RequestBody BulkWaterPurchaseRequest request
    ) {

        return ResponseEntity.ok(
                bulkWaterPurchaseService.updatePurchase(
                        communityId,
                        purchaseId,
                        request
                )
        );
    }


    // ============================================================
    // DELETE PURCHASE
    // ============================================================

    @DeleteMapping("/{purchaseId}")
    public ResponseEntity<Void> deletePurchase(
            @PathVariable Long purchaseId,
            @RequestParam Long communityId
    ) {

        bulkWaterPurchaseService.deletePurchase(
                communityId,
                purchaseId
        );

        return ResponseEntity.noContent().build();
    }
}