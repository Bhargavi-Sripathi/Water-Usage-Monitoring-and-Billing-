package com.wm.wm.repository;

import com.wm.wm.entity.HouseholdBillingProfile;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface HouseholdBillingProfileRepository
        extends JpaRepository<HouseholdBillingProfile, Long> {

    Optional<HouseholdBillingProfile> findByUserId(
            Long userId
    );

    List<HouseholdBillingProfile> findByUserCommunityId(
            Long communityId
    );

    List<HouseholdBillingProfile>
    findByUserCommunityIdAndHasMeter(
            Long communityId,
            Boolean hasMeter
    );
}