package com.wm.wm.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(
        name = "payment_delay_slabs",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uq_payment_delay_slab",
                        columnNames = {"community_id", "delay_days"}
                )
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PaymentDelaySlab {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(
            name = "community_id",
            nullable = false
    )
    private Community community;

    @Column(
            name = "delay_days",
            nullable = false
    )
    private Integer delayDays;

    @Column(
            name = "surcharge",
            nullable = false
    )
    private BigDecimal surcharge = BigDecimal.ZERO;
}