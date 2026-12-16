package com.wm.wm.service;

import com.wm.wm.entity.Announcement;
import com.wm.wm.entity.Community;
import com.wm.wm.entity.User;
import com.wm.wm.repository.AnnouncementRepository;
import com.wm.wm.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

@Service
public class AnnouncementService {

    private final AnnouncementRepository announcementRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;
    private final EmailService emailService;
    private final AuthenticationService authenticationService;

    public AnnouncementService(
            AnnouncementRepository announcementRepository,
            UserRepository userRepository,
            NotificationService notificationService,
            EmailService emailService,
            AuthenticationService authenticationService
    ) {
        this.announcementRepository = announcementRepository;
        this.userRepository = userRepository;
        this.notificationService = notificationService;
        this.emailService = emailService;
        this.authenticationService = authenticationService;
    }

    // ==========================================
    // CREATE ANNOUNCEMENT
    // ==========================================

    public Announcement createAnnouncement(
            String title,
            String message,
            String priority,
            String recipientType,
            List<Long> residentIds
    ) {

        // ------------------------------------------
        // AUTHENTICATION
        // ------------------------------------------

        User currentUser =
                authenticationService.getCurrentUser();

        // ------------------------------------------
        // COMMUNITY ADMIN CHECK
        // ------------------------------------------

        if (!authenticationService.hasRole("COMMUNITY_ADMIN")
                && !authenticationService.hasRole("ADMIN")) {

            throw new RuntimeException(
                    "Only Community Admin can create announcements"
            );
        }

        // ------------------------------------------
        // COMMUNITY CHECK
        // ------------------------------------------

        Community community =
                currentUser.getCommunity();

        if (community == null) {

            throw new RuntimeException(
                    "Community not found for current user"
            );
        }

        // ------------------------------------------
        // VALIDATE INPUT
        // ------------------------------------------

        if (title == null || title.trim().isEmpty()) {

            throw new RuntimeException(
                    "Announcement title is required"
            );
        }

        if (message == null || message.trim().isEmpty()) {

            throw new RuntimeException(
                    "Announcement message is required"
            );
        }

        if (priority == null || priority.trim().isEmpty()) {
            priority = "INFO";
        }

        priority = priority.trim().toUpperCase();

        if (!priority.equals("URGENT")
                && !priority.equals("NORMAL")
                && !priority.equals("INFO")) {

            throw new RuntimeException(
                    "Invalid announcement priority"
            );
        }



        if (recipientType == null || recipientType.trim().isEmpty()) {
            recipientType = "ALL";
        }

        recipientType = recipientType.trim().toUpperCase();

        if (!recipientType.equals("ALL")
                && !recipientType.equals("SELECTED")) {

            throw new RuntimeException(
                    "Recipient type must be ALL or SELECTED"
            );
        }



        List<User> residents;

        if (recipientType.equals("ALL")) {

            residents = userRepository.findByCommunityIdAndRole(
                    community.getId(),
                    "RESIDENT"
            );

        } else {

            if (residentIds == null || residentIds.isEmpty()) {
                throw new RuntimeException(
                        "Please select at least one resident"
                );
            }

            List<Long> uniqueResidentIds =
                    new ArrayList<>(new HashSet<>(residentIds));

            residents = userRepository.findAllById(uniqueResidentIds);

            if (residents.size() != uniqueResidentIds.size()) {
                throw new RuntimeException(
                        "One or more selected residents were not found"
                );
            }

            for (User resident : residents) {

                if (!"RESIDENT".equalsIgnoreCase(resident.getRole())) {
                    throw new RuntimeException(
                            "Only residents can receive announcements"
                    );
                }

                if (resident.getCommunity() == null
                        || !resident.getCommunity().getId()
                        .equals(community.getId())) {

                    throw new RuntimeException(
                            "Selected resident does not belong to your community"
                    );
                }
            }
        }
        // ------------------------------------------
        // CREATE ANNOUNCEMENT
        // ------------------------------------------

        Announcement announcement =
                new Announcement();

        announcement.setCommunity(community);
        announcement.setTitle(title.trim());
        announcement.setMessage(message.trim());
        announcement.setPriority(priority);
        announcement.setRecipientType(recipientType);
        announcement.setRecipients(residents);
        Announcement savedAnnouncement =
                announcementRepository.save(announcement);



        // ------------------------------------------
        // SEND NOTIFICATION + EMAIL
        // ------------------------------------------

        for (User resident : residents) {

            // In-app notification
            String notificationSeverity;

            if ("URGENT".equalsIgnoreCase(savedAnnouncement.getPriority())) {
                notificationSeverity = "CRITICAL";
            } else {
                notificationSeverity = "INFO";
            }

            notificationService.createNotification(
                    community,
                    resident,
                    "ANNOUNCEMENT",
                    savedAnnouncement.getTitle(),
                    savedAnnouncement.getMessage(),
                    notificationSeverity
            );

            // Email notification
            emailService.sendAnnouncementEmail(
                    resident.getEmail(),
                    resident.getFullName(),
                    savedAnnouncement.getTitle(),
                    savedAnnouncement.getMessage(),
                    community.getCommunityName(),
                    priority
            );
        }

        return savedAnnouncement;
    }

    // ==========================================
    // GET COMMUNITY ANNOUNCEMENTS
    // ==========================================

    public List<Announcement> getCommunityAnnouncements() {

        User currentUser =
                authenticationService.getCurrentUser();

        if (!authenticationService.hasRole("COMMUNITY_ADMIN")
                && !authenticationService.hasRole("ADMIN")) {

            throw new RuntimeException(
                    "Only Community Admin can view announcements"
            );
        }

        Long communityId =
                authenticationService.getCurrentCommunityId();

        if (communityId == null) {

            throw new RuntimeException(
                    "Community not found for current user"
            );
        }

        return announcementRepository
                .findByCommunityIdOrderByCreatedAtDesc(
                        communityId
                );
    }
}