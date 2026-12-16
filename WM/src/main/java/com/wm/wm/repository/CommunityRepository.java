package com.wm.wm.repository;

import com.wm.wm.entity.Community;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CommunityRepository
        extends JpaRepository<Community, Long> {

    // Find existing community by name
    Optional<Community> findByCommunityNameIgnoreCase(
            String communityName
    );
}