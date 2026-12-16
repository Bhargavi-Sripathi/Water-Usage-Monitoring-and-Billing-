package com.wm.wm.repository;

import com.wm.wm.entity.Announcement;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AnnouncementRepository
        extends JpaRepository<Announcement, Long> {

    List<Announcement> findByCommunityIdOrderByCreatedAtDesc(Long communityId);
}