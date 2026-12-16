package com.wm.wm.repository;

import com.wm.wm.entity.PaymentDelaySlab;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface PaymentDelaySlabRepository
        extends JpaRepository<PaymentDelaySlab, Long> {

    List<PaymentDelaySlab> findByCommunityIdOrderByDelayDaysAsc(
            Long communityId
    );

    @Modifying(
            flushAutomatically = true,
            clearAutomatically = true
    )
    @Query(
            value = "DELETE FROM payment_delay_slabs WHERE community_id = :communityId",
            nativeQuery = true
    )
    int deleteAllByCommunityId(
            @Param("communityId") Long communityId
    );
}