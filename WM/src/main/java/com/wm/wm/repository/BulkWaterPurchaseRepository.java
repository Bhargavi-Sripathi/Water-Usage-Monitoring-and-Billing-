package com.wm.wm.repository;

import com.wm.wm.entity.BulkWaterPurchase;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BulkWaterPurchaseRepository
        extends JpaRepository<BulkWaterPurchase, Long> {

    List<BulkWaterPurchase> findByCommunityIdOrderByPurchaseDateDesc(
            Long communityId
    );

    List<BulkWaterPurchase> findByCommunityIdAndBillingCycleIdOrderByPurchaseDateDesc(
            Long communityId,
            Long billingCycleId
    );

    Optional<BulkWaterPurchase> findByIdAndCommunityId(
            Long id,
            Long communityId
    );
}