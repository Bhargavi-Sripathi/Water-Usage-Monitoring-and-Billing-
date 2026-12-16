package com.wm.wm.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "cost_distributions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CostDistribution {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "billing_cycle_id", nullable = false)
    private BillingCycle billingCycle;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne
    @JoinColumn(name = "invoice_id")
    private Invoice invoice;

    @Column(name = "consumption_kl", nullable = false)
    private BigDecimal consumptionKl = BigDecimal.ZERO;

    @Column(name = "distribution_method", nullable = false)
    private String distributionMethod;

    @Column(name = "area_sqft")
    private BigDecimal areaSqft;

    @Column(name = "allocated_cost", nullable = false)
    private BigDecimal allocatedCost = BigDecimal.ZERO;
}