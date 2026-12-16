package com.wm.wm.repository;

import com.wm.wm.entity.TariffPlan;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TariffPlanRepository
        extends JpaRepository<TariffPlan, Long> {

    List<TariffPlan> findByCommunityIdOrderByCreatedAtDesc(
            Long communityId
    );

    Optional<TariffPlan> findByIdAndCommunityId(
            Long id,
            Long communityId
    );

    boolean existsByCommunityIdAndPlanName(
            Long communityId,
            String planName
    );
}