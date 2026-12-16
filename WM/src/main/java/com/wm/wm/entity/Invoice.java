package com.wm.wm.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "invoices")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Invoice {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "invoice_number", nullable = false, unique = true)
    private String invoiceNumber;

    @ManyToOne
    @JoinColumn(name = "billing_cycle_id", nullable = false)
    private BillingCycle billingCycle;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "flat_number")
    private String flatNumber;

    @Column(name = "consumption_kl", nullable = false)
    private BigDecimal consumptionKl = BigDecimal.ZERO;

    @Column(name = "base_water_rate", nullable = false)
    private BigDecimal baseWaterRate = BigDecimal.ZERO;

    @Column(name = "base_water_price", nullable = false)
    private BigDecimal baseWaterPrice = BigDecimal.ZERO;

    @Column(name = "water_charge", nullable = false)
    private BigDecimal waterCharge = BigDecimal.ZERO;

    @Column(name = "shared_area_charge", nullable = false)
    private BigDecimal sharedAreaCharge = BigDecimal.ZERO;

    @Column(name = "adjustment", nullable = false)
    private BigDecimal adjustment = BigDecimal.ZERO;

    @Column(name = "total_amount", nullable = false)
    private BigDecimal totalAmount = BigDecimal.ZERO;

    @Column(name = "due_date")
    private LocalDate dueDate;

    @Column(name = "status", nullable = false)
    private String status = "UNPAID";

    @Column(name = "generated_at")
    private LocalDateTime generatedAt;

    @Column(name = "paid_at")
    private LocalDateTime paidAt;

    @PrePersist
    protected void onCreate() {

        if (generatedAt == null) {
            generatedAt = LocalDateTime.now();
        }

        if (status == null || status.isBlank()) {
            status = "UNPAID";
        }

        if (consumptionKl == null) {
            consumptionKl = BigDecimal.ZERO;
        }

        if (waterCharge == null) {
            waterCharge = BigDecimal.ZERO;
        }

        if (sharedAreaCharge == null) {
            sharedAreaCharge = BigDecimal.ZERO;
        }

        if (adjustment == null) {
            adjustment = BigDecimal.ZERO;
        }

        if (totalAmount == null) {
            totalAmount = BigDecimal.ZERO;
        }
    }
}