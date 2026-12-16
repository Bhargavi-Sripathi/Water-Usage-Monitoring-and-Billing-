package com.wm.wm.repository;

import com.wm.wm.entity.CostDistribution;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CostDistributionRepository
        extends JpaRepository<CostDistribution, Long> {

    List<CostDistribution>
    findByBillingCycleCommunityIdOrderByAllocatedCostDesc(
            Long communityId
    );

    List<CostDistribution>
    findByBillingCycleIdAndBillingCycleCommunityIdOrderByAllocatedCostDesc(
            Long billingCycleId,
            Long communityId
    );

    boolean existsByBillingCycleIdAndUserId(
            Long billingCycleId,
            Long userId
    );

    void deleteByBillingCycleId(
            Long billingCycleId
    );
}