package com.wm.wm.controller;

import com.wm.wm.service.AlertEngineService;
import com.wm.wm.service.AuthenticationService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/alerts")
@CrossOrigin(origins = "http://localhost:5173")
public class AlertEngineController {

    private final AlertEngineService alertEngineService;
    private final AuthenticationService authenticationService;

    public AlertEngineController(
            AlertEngineService alertEngineService,
            AuthenticationService authenticationService) {

        this.alertEngineService = alertEngineService;
        this.authenticationService = authenticationService;
    }

    @PostMapping("/check")
    public ResponseEntity<?> runAlertCheck(
            @RequestParam Long communityId) {

        try {
            // Check authentication
            authenticationService.getCurrentUser();

            // Only admin-type users can manually trigger alert checks
            if (!authenticationService.isAdmin()) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body("{\"message\":\"Only community admins can run alert checks\"}");
            }

            // Check community access
            Long currentCommunityId =
                    authenticationService.getCurrentCommunityId();

            if (currentCommunityId == null) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body("{\"message\":\"Authenticated user is not associated with a community\"}");
            }

            if (!currentCommunityId.equals(communityId)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body("{\"message\":\"You cannot run alerts for another community\"}");
            }

            // Run alert engine
            alertEngineService.runAlertChecks(communityId);

            return ResponseEntity.ok(
                    "{\"message\":\"Alert check completed successfully for community "
                            + communityId + "\"}"
            );

        } catch (RuntimeException e) {

            String message = e.getMessage();

            if (message == null) {
                message = "Authentication or authorization failed";
            }

            if (message.contains("not authenticated")
                    || message.contains("Authenticated user not found")
                    || message.contains("Invalid authenticated user")) {

                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body("{\"message\":\"" + message + "\"}");
            }

            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("{\"message\":\"" + message + "\"}");
        }
    }
}