package com.wm.wm.controller;

import com.wm.wm.dto.AlertSettingRequest;
import com.wm.wm.entity.AlertSetting;
import com.wm.wm.service.AlertSettingService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/alert-settings")
@CrossOrigin
public class AlertSettingController {

    private final AlertSettingService alertSettingService;

    public AlertSettingController(
            AlertSettingService alertSettingService) {
        this.alertSettingService = alertSettingService;
    }

    @GetMapping
    public ResponseEntity<AlertSetting> getSettings(
            @RequestParam Long communityId) {

        return ResponseEntity.ok(
                alertSettingService.getSettings(communityId)
        );
    }

    @PostMapping
    public ResponseEntity<AlertSetting> saveSettings(
            @RequestBody AlertSettingRequest request) {

        return ResponseEntity.ok(
                alertSettingService.saveSettings(request)
        );
    }
}