package com.wm.wm.repository;

import com.wm.wm.entity.BillingCycle;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.time.LocalDate;

public interface BillingCycleRepository
        extends JpaRepository<BillingCycle, Long> {

    List<BillingCycle> findByCommunityIdOrderByStartDateDesc(Long communityId);

    Optional<BillingCycle> findByIdAndCommunityId(
            Long id,
            Long communityId
    );

    boolean existsByCommunityIdAndCycleName(
            Long communityId,
            String cycleName
    );

    Optional<BillingCycle> findByCommunityIdAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
            Long communityId,
            LocalDate readingDate1,
            LocalDate readingDate2
    );

}