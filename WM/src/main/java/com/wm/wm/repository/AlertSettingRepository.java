package com.wm.wm.repository;

import com.wm.wm.entity.AlertSetting;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AlertSettingRepository extends JpaRepository<AlertSetting, Long> {

    Optional<AlertSetting> findByCommunityId(Long communityId);
}