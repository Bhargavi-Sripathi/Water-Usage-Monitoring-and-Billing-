package com.wm.wm.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "household_billing_profiles")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class HouseholdBillingProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @ManyToOne
    @JoinColumn(name = "tariff_plan_id")
    private TariffPlan tariffPlan;

    @Column(name = "area_sqft")
    private BigDecimal areaSqft;

    @Column(name = "has_meter", nullable = false)
    private Boolean hasMeter = true;

    @PrePersist
    protected void onCreate() {

        if (hasMeter == null) {
            hasMeter = true;
        }
    }
}