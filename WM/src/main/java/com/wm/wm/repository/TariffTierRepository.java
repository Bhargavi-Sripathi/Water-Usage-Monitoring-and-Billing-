package com.wm.wm.repository;

import com.wm.wm.entity.TariffTier;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TariffTierRepository
        extends JpaRepository<TariffTier, Long> {

    List<TariffTier> findByTariffPlanIdOrderByTierNumberAsc(
            Long tariffPlanId
    );

    void deleteByTariffPlanId(Long tariffPlanId);
}