package com.wm.wm.repository;

import com.wm.wm.entity.WaterLeakage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface WaterLeakageRepository extends JpaRepository<WaterLeakage, Long> {

    List<WaterLeakage> findByCommunityId(Long communityId);
}