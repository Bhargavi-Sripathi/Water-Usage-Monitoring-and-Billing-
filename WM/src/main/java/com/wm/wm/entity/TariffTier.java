package com.wm.wm.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "tariff_tiers")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TariffTier {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "tariff_plan_id", nullable = false)
    @JsonIgnore
    private TariffPlan tariffPlan;

    @Column(name = "tier_number", nullable = false)
    private Integer tierNumber;

    @Column(name = "from_kl", nullable = false)
    private BigDecimal fromKl;

    @Column(name = "to_kl")
    private BigDecimal toKl;

    @Column(name = "rate_per_kl", nullable = false)
    private BigDecimal ratePerKl;
}