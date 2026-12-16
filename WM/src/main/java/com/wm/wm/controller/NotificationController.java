
        package com.wm.wm.controller;

import com.wm.wm.dto.NotificationResponse;
import com.wm.wm.service.NotificationService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/notifications")
@CrossOrigin(origins = "http://localhost:5173")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(
            NotificationService notificationService) {

        this.notificationService =
                notificationService;
    }

    /*
     * =====================================================
     * GET ALL COMMUNITY NOTIFICATIONS
     * =====================================================
     */
    @GetMapping("/community")
    public ResponseEntity<?> getCommunityNotifications(
            @RequestParam Long communityId) {

        try {

            return ResponseEntity.ok(
                    notificationService
                            .getCommunityNotifications(
                                    communityId
                            )
            );

        } catch (RuntimeException e) {

            return ResponseEntity
                    .status(getStatus(e.getMessage()))
                    .body(
                            Map.of(
                                    "message",
                                    e.getMessage()
                            )
                    );
        }
    }

    /*
     * =====================================================
     * GET RESIDENT NOTIFICATIONS
     * =====================================================
     */
    @GetMapping("/resident/{userId}")
    public ResponseEntity<?> getResidentNotifications(
            @PathVariable Long userId,
            @RequestParam Long communityId) {

        try {

            return ResponseEntity.ok(
                    notificationService
                            .getResidentNotifications(
                                    communityId,
                                    userId
                            )
            );

        } catch (RuntimeException e) {

            return ResponseEntity
                    .status(getStatus(e.getMessage()))
                    .body(
                            Map.of(
                                    "message",
                                    e.getMessage()
                            )
                    );
        }
    }

    /*
     * =====================================================
     * GET UNREAD RESIDENT NOTIFICATIONS
     * =====================================================
     */
    @GetMapping("/resident/{userId}/unread")
    public ResponseEntity<?> getUnreadResidentNotifications(
            @PathVariable Long userId,
            @RequestParam Long communityId) {

        try {

            return ResponseEntity.ok(
                    notificationService
                            .getUnreadResidentNotifications(
                                    communityId,
                                    userId
                            )
            );

        } catch (RuntimeException e) {

            return ResponseEntity
                    .status(getStatus(e.getMessage()))
                    .body(
                            Map.of(
                                    "message",
                                    e.getMessage()
                            )
                    );
        }
    }

    /*
     * =====================================================
     * MARK NOTIFICATION AS READ
     * =====================================================
     */
    @PutMapping("/{notificationId}/read")
    public ResponseEntity<?> markAsRead(
            @PathVariable Long notificationId,
            @RequestParam Long communityId,
            @RequestParam Long userId) {

        try {

            return ResponseEntity.ok(
                    notificationService.markAsRead(
                            notificationId,
                            communityId,
                            userId
                    )
            );

        } catch (RuntimeException e) {

            return ResponseEntity
                    .status(getStatus(e.getMessage()))
                    .body(
                            Map.of(
                                    "message",
                                    e.getMessage()
                            )
                    );
        }
    }

    /*
     * =====================================================
     * ERROR STATUS
     * =====================================================
     */
    private HttpStatus getStatus(String message) {

        if (message == null) {
            return HttpStatus.BAD_REQUEST;
        }

        if (message.contains("not authorized")
                || message.contains("Only community admins")
                || message.contains("another community")
                || message.contains("another resident")
                || message.contains("not assigned")) {

            return HttpStatus.FORBIDDEN;
        }

        if (message.contains("not authenticated")
                || message.contains("Invalid authenticated user")) {

            return HttpStatus.UNAUTHORIZED;
        }

        return HttpStatus.BAD_REQUEST;
    }
}
