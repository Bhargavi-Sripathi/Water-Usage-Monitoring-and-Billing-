package com.wm.wm.controller;

import com.wm.wm.service.WaterRateSettingService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Map;

@RestController
@RequestMapping("/api/water-rate")
public class WaterRateSettingController {

    private final WaterRateSettingService waterRateSettingService;

    public WaterRateSettingController(
            WaterRateSettingService waterRateSettingService
    ) {
        this.waterRateSettingService =
                waterRateSettingService;
    }


    @GetMapping("/{communityId}")
    public ResponseEntity<Map<String, Object>> getBaseWaterRate(
            @PathVariable Long communityId
    ) {

        BigDecimal rate =
                waterRateSettingService
                        .getBaseWaterRate(communityId);

        return ResponseEntity.ok(
                Map.of(
                        "communityId", communityId,
                        "baseWaterRate", rate
                )
        );
    }


    @PutMapping("/{communityId}")
    public ResponseEntity<Map<String, Object>> updateBaseWaterRate(
            @PathVariable Long communityId,
            @RequestBody Map<String, BigDecimal> request
    ) {

        BigDecimal baseWaterRate =
                request.get("baseWaterRate");

        BigDecimal updatedRate =
                waterRateSettingService
                        .updateBaseWaterRate(
                                communityId,
                                baseWaterRate
                        );

        return ResponseEntity.ok(
                Map.of(
                        "communityId", communityId,
                        "baseWaterRate", updatedRate
                )
        );
    }
}