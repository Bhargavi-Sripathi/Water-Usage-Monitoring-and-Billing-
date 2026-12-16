
        package com.wm.wm.service;

import com.wm.wm.dto.NotificationResponse;
import com.wm.wm.entity.Community;
import com.wm.wm.entity.Notification;
import com.wm.wm.entity.User;
import com.wm.wm.repository.NotificationRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final AuthenticationService authenticationService;

    public NotificationService(
            NotificationRepository notificationRepository,
            AuthenticationService authenticationService) {

        this.notificationRepository = notificationRepository;
        this.authenticationService = authenticationService;
    }

    /*
     * =====================================================
     * CREATE NOTIFICATION
     * =====================================================
     *
     * Used internally by alert/payment services.
     * Do not expose this directly through controller.
     */
    public Notification createNotification(
            Community community,
            User user,
            String notificationType,
            String title,
            String message,
            String severity) {

        if (community == null) {
            throw new RuntimeException("Community is required");
        }

        if (user == null) {
            throw new RuntimeException("User is required");
        }

        Notification notification = new Notification();

        notification.setCommunity(community);
        notification.setUser(user);
        notification.setNotificationType(notificationType);
        notification.setTitle(title);
        notification.setMessage(message);
        notification.setSeverity(severity);
        notification.setRead(false);

        return notificationRepository.save(notification);
    }

    /*
     * =====================================================
     * COMMUNITY NOTIFICATIONS
     * =====================================================
     *
     * Only ADMIN / COMMUNITY_ADMIN / MAIN_ADMIN
     * of the same community can access.
     */
    public List<NotificationResponse> getCommunityNotifications(
            Long communityId) {

        if (communityId == null) {
            throw new RuntimeException("Community ID is required");
        }

        User currentUser =
                authenticationService.getCurrentUser();

        validateAdminCommunityAccess(
                currentUser,
                communityId
        );

        return notificationRepository
                .findByCommunityIdOrderByCreatedAtDesc(
                        communityId
                )
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    /*
     * =====================================================
     * RESIDENT NOTIFICATIONS
     * =====================================================
     *
     * Resident can access only their own notifications.
     *
     * Admin can access residents only inside
     * the admin's own community.
     */
    public List<NotificationResponse> getResidentNotifications(
            Long communityId,
            Long userId) {

        validateIds(
                communityId,
                userId
        );

        User currentUser =
                authenticationService.getCurrentUser();

        validateResidentOrAdminAccess(
                currentUser,
                communityId,
                userId
        );

        return notificationRepository
                .findByCommunityIdAndUserIdOrderByCreatedAtDesc(
                        communityId,
                        userId
                )
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    /*
     * =====================================================
     * UNREAD RESIDENT NOTIFICATIONS
     * =====================================================
     */
    public List<NotificationResponse> getUnreadResidentNotifications(
            Long communityId,
            Long userId) {

        validateIds(
                communityId,
                userId
        );

        User currentUser =
                authenticationService.getCurrentUser();

        validateResidentOrAdminAccess(
                currentUser,
                communityId,
                userId
        );

        return notificationRepository
                .findByCommunityIdAndUserIdAndReadFalseOrderByCreatedAtDesc(
                        communityId,
                        userId
                )
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    /*
     * =====================================================
     * MARK NOTIFICATION AS READ
     * =====================================================
     *
     * Resident can mark only their own notification.
     *
     * Admin can mark notifications only inside
     * their own community.
     */
    public NotificationResponse markAsRead(
            Long notificationId,
            Long communityId,
            Long userId) {

        if (notificationId == null) {
            throw new RuntimeException(
                    "Notification ID is required"
            );
        }

        validateIds(
                communityId,
                userId
        );

        User currentUser =
                authenticationService.getCurrentUser();

        validateResidentOrAdminAccess(
                currentUser,
                communityId,
                userId
        );

        Notification notification =
                notificationRepository
                        .findById(notificationId)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Notification not found"
                                )
                        );

        if (notification.getCommunity() == null ||
                !notification.getCommunity()
                        .getId()
                        .equals(communityId)) {

            throw new RuntimeException(
                    "Notification does not belong to this community"
            );
        }

        if (notification.getUser() == null ||
                !notification.getUser()
                        .getId()
                        .equals(userId)) {

            throw new RuntimeException(
                    "Notification does not belong to this resident"
            );
        }

        notification.setRead(true);

        return toResponse(
                notificationRepository.save(notification)
        );
    }

    /*
     * =====================================================
     * ADMIN COMMUNITY ACCESS
     * =====================================================
     */
    private void validateAdminCommunityAccess(
            User currentUser,
            Long communityId) {

        if (!isAdmin(currentUser)) {
            throw new RuntimeException(
                    "Only community admins can access community notifications"
            );
        }

        if (currentUser.getCommunity() == null) {
            throw new RuntimeException(
                    "Admin is not assigned to a community"
            );
        }

        if (!currentUser.getCommunity()
                .getId()
                .equals(communityId)) {

            throw new RuntimeException(
                    "You cannot access another community's notifications"
            );
        }
    }

    /*
     * =====================================================
     * RESIDENT / ADMIN ACCESS
     * =====================================================
     */
    private void validateResidentOrAdminAccess(
            User currentUser,
            Long communityId,
            Long userId) {

        if (currentUser.getCommunity() == null) {
            throw new RuntimeException(
                    "User is not assigned to a community"
            );
        }

        if (!currentUser.getCommunity()
                .getId()
                .equals(communityId)) {

            throw new RuntimeException(
                    "You cannot access another community's notifications"
            );
        }

        if (isResident(currentUser)) {

            if (!currentUser.getId()
                    .equals(userId)) {

                throw new RuntimeException(
                        "You cannot access another resident's notifications"
                );
            }

            return;
        }

        if (isAdmin(currentUser)) {
            return;
        }

        throw new RuntimeException(
                "You are not authorized to access notifications"
        );
    }

    /*
     * =====================================================
     * ROLE HELPERS
     * =====================================================
     */
    private boolean isResident(User user) {

        return user != null &&
                "RESIDENT".equalsIgnoreCase(
                        user.getRole()
                );
    }

    private boolean isAdmin(User user) {

        if (user == null ||
                user.getRole() == null) {

            return false;
        }

        String role =
                user.getRole();

        return "ADMIN".equalsIgnoreCase(role)
                || "COMMUNITY_ADMIN".equalsIgnoreCase(role)
                || "MAIN_ADMIN".equalsIgnoreCase(role);
    }

    /*
     * =====================================================
     * ID VALIDATION
     * =====================================================
     */
    private void validateIds(
            Long communityId,
            Long userId) {

        if (communityId == null) {
            throw new RuntimeException(
                    "Community ID is required"
            );
        }

        if (userId == null) {
            throw new RuntimeException(
                    "User ID is required"
            );
        }
    }

    /*
     * =====================================================
     * ENTITY → RESPONSE DTO
     * =====================================================
     */
    private NotificationResponse toResponse(
            Notification notification) {

        NotificationResponse response =
                new NotificationResponse();

        response.setId(
                notification.getId()
        );

        response.setCommunityId(
                notification.getCommunity().getId()
        );

        response.setUserId(
                notification.getUser().getId()
        );

        response.setNotificationType(
                notification.getNotificationType()
        );

        response.setTitle(
                notification.getTitle()
        );

        response.setMessage(
                notification.getMessage()
        );

        response.setSeverity(
                notification.getSeverity()
        );

        response.setRead(
                notification.getRead()
        );

        response.setCreatedAt(
                notification.getCreatedAt()
        );

        return response;
    }
}

