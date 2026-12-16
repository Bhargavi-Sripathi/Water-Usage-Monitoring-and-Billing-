package com.wm.wm.service;

import com.wm.wm.entity.WaterRateSetting;
import com.wm.wm.repository.WaterRateSettingRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
public class WaterRateSettingService {

    private final WaterRateSettingRepository waterRateSettingRepository;

    public WaterRateSettingService(
            WaterRateSettingRepository waterRateSettingRepository
    ) {
        this.waterRateSettingRepository =
                waterRateSettingRepository;
    }

    public BigDecimal getBaseWaterRate(Long communityId) {

        return waterRateSettingRepository
                .findByCommunityId(communityId)
                .map(WaterRateSetting::getBaseWaterRate)
                .orElse(new BigDecimal("5.00"));
    }


    public BigDecimal updateBaseWaterRate(
            Long communityId,
            BigDecimal baseWaterRate
    ) {

        if (baseWaterRate == null ||
                baseWaterRate.compareTo(BigDecimal.ZERO) <= 0) {

            throw new IllegalArgumentException(
                    "Base water rate must be greater than zero."
            );
        }

        baseWaterRate =
                baseWaterRate.setScale(
                        2,
                        java.math.RoundingMode.HALF_UP
                );

        WaterRateSetting setting =
                waterRateSettingRepository
                        .findByCommunityId(communityId)
                        .orElseGet(() -> {

                            WaterRateSetting newSetting =
                                    new WaterRateSetting();

                            newSetting.setCommunityId(
                                    communityId
                            );

                            return newSetting;
                        });

        setting.setBaseWaterRate(
                baseWaterRate
        );

        waterRateSettingRepository.save(
                setting
        );

        return baseWaterRate;
    }
}