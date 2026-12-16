package com.wm.wm.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "water_rate_settings")
@Getter
@Setter
@NoArgsConstructor
public class WaterRateSetting {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "community_id", nullable = false, unique = true)
    private Long communityId;

    @Column(name = "base_water_rate", nullable = false, precision = 10, scale = 2)
    private BigDecimal baseWaterRate = new BigDecimal("5.00");
}