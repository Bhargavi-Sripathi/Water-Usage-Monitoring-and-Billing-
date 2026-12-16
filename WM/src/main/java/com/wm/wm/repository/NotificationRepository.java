package com.wm.wm.repository;

import com.wm.wm.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NotificationRepository extends JpaRepository<Notification, Long> {

    List<Notification> findByCommunityIdOrderByCreatedAtDesc(
            Long communityId
    );

    List<Notification> findByCommunityIdAndUserIdOrderByCreatedAtDesc(
            Long communityId,
            Long userId
    );

    List<Notification> findByCommunityIdAndUserIdAndReadFalseOrderByCreatedAtDesc(
            Long communityId,
            Long userId
    );
    boolean existsByUserIdAndNotificationTypeAndMessage(
            Long userId,
            String notificationType,
            String message
    );
}