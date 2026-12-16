package com.wm.wm.controller;

import com.wm.wm.entity.WaterLeakage;
import com.wm.wm.service.WaterLeakageService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/water-leakages")
@CrossOrigin
public class WaterLeakageController {

    private final WaterLeakageService waterLeakageService;

    public WaterLeakageController(
            WaterLeakageService waterLeakageService
    ) {
        this.waterLeakageService = waterLeakageService;
    }

    // =========================================================
    // CREATE LEAKAGE
    // =========================================================

    @PostMapping
    public ResponseEntity<WaterLeakage> createLeakage(
            @RequestBody WaterLeakage leakage
    ) {

        return ResponseEntity.ok(
                waterLeakageService.createLeakage(leakage)
        );
    }


    // =========================================================
    // GET ALL COMMUNITY LEAKAGES
    // =========================================================

    @GetMapping
    public ResponseEntity<List<WaterLeakage>> getCommunityLeakages() {

        return ResponseEntity.ok(
                waterLeakageService.getCommunityLeakages()
        );
    }


    // =========================================================
    // GET SINGLE LEAKAGE
    // =========================================================

    @GetMapping("/{id}")
    public ResponseEntity<WaterLeakage> getLeakageById(
            @PathVariable Long id
    ) {

        return ResponseEntity.ok(
                waterLeakageService.getLeakageById(id)
        );
    }


    // =========================================================
    // UPDATE LEAKAGE
    // =========================================================

    @PutMapping("/{id}")
    public ResponseEntity<WaterLeakage> updateLeakage(
            @PathVariable Long id,
            @RequestBody WaterLeakage leakage
    ) {

        return ResponseEntity.ok(
                waterLeakageService.updateLeakage(
                        id,
                        leakage
                )
        );
    }


    // =========================================================
    // DELETE LEAKAGE
    // =========================================================

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteLeakage(
            @PathVariable Long id
    ) {

        waterLeakageService.deleteLeakage(id);

        return ResponseEntity.ok(
                "Water leakage deleted successfully"
        );
    }
}