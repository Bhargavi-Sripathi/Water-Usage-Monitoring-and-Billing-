package com.wm.wm.repository;

import com.wm.wm.entity.WaterRateSetting;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface WaterRateSettingRepository
        extends JpaRepository<WaterRateSetting, Long> {

    Optional<WaterRateSetting> findByCommunityId(Long communityId);
}