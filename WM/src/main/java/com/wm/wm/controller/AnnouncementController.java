package com.wm.wm.controller;

import com.wm.wm.entity.Announcement;
import com.wm.wm.service.AnnouncementService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/announcements")
@CrossOrigin
public class AnnouncementController {

    private final AnnouncementService announcementService;

    public AnnouncementController(
            AnnouncementService announcementService
    ) {
        this.announcementService = announcementService;
    }

    // ==========================================
    // CREATE ANNOUNCEMENT
    // ==========================================

    @PostMapping
    public ResponseEntity<?> createAnnouncement(
            @RequestBody Map<String, Object> request
    ) {

        try {

            String title = (String) request.get("title");
            String message = (String) request.get("message");
            String priority = (String) request.get("priority");
            String recipientType = (String) request.get("recipientType");

            List<Long> residentIds = new ArrayList<>();

            Object residentIdsObject = request.get("residentIds");

            if (residentIdsObject instanceof List<?> list) {

                for (Object id : list) {

                    if (id instanceof Number number) {
                        residentIds.add(number.longValue());
                    }
                }
            }
            Announcement announcement =
                    announcementService.createAnnouncement(
                            title,
                            message,
                            priority,
                            recipientType,
                            residentIds
                    );

            Map<String, Object> response =
                    new LinkedHashMap<>();

            response.put("message",
                    "Announcement created successfully");

            response.put("id",
                    announcement.getId());

            response.put("title",
                    announcement.getTitle());
            response.put(
                    "priority",
                    announcement.getPriority()
            );

            response.put("announcementMessage",
                    announcement.getMessage());

            response.put("community",
                    announcement.getCommunity()
                            .getCommunityName());

            response.put("createdAt",
                    announcement.getCreatedAt());

            response.put(
                    "recipientType",
                    announcement.getRecipientType()
            );

            if ("ALL".equalsIgnoreCase(
                    announcement.getRecipientType())) {

                response.put(
                        "recipientMessage",
                        "Sent to all residents"
                );

            } else {

                response.put(
                        "recipientMessage",
                        "Sent to "
                                + announcement.getRecipients().size()
                                + " residents"
                );
            }


            return ResponseEntity.ok(response);

        } catch (RuntimeException e) {

            return ResponseEntity
                    .status(403)
                    .body(Map.of(
                            "message",
                            e.getMessage()
                    ));
        }
    }

    // ==========================================
    // GET COMMUNITY ANNOUNCEMENTS
    // ==========================================

    @GetMapping
    public ResponseEntity<?> getCommunityAnnouncements() {

        try {

            List<Announcement> announcements =
                    announcementService.getCommunityAnnouncements();

            List<Map<String, Object>> response =
                    announcements.stream()
                            .map(announcement -> {

                                Map<String, Object> item =
                                        new LinkedHashMap<>();

                                item.put(
                                        "id",
                                        announcement.getId()
                                );

                                item.put(
                                        "title",
                                        announcement.getTitle()
                                );

                                item.put(
                                        "message",
                                        announcement.getMessage()
                                );

                                item.put(
                                        "priority",
                                        announcement.getPriority()
                                );

                                item.put(
                                        "recipientType",
                                        announcement.getRecipientType()
                                );

                                item.put(
                                        "createdAt",
                                        announcement.getCreatedAt()
                                );

                                if ("ALL".equalsIgnoreCase(
                                        announcement.getRecipientType())) {

                                    item.put(
                                            "recipientMessage",
                                            "Sent to all residents"
                                    );

                                } else {

                                    item.put(
                                            "recipientMessage",
                                            "Sent to "
                                                    + announcement
                                                    .getRecipients()
                                                    .size()
                                                    + " residents"
                                    );
                                }

                                return item;

                            })
                            .toList();

            return ResponseEntity.ok(response);

        } catch (RuntimeException e) {

            return ResponseEntity
                    .status(403)
                    .body(
                            Map.of(
                                    "message",
                                    e.getMessage()
                            )
                    );
        }
    }
}