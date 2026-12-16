package com.wm.wm.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "alert_settings")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AlertSetting {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "community_id", nullable = false, unique = true)
    private Community community;

    @Column(name = "usage_threshold_kl", nullable = false)
    private BigDecimal usageThresholdKl = new BigDecimal("100.00");

    @Column(name = "leakage_detection_enabled", nullable = false)
    private Boolean leakageDetectionEnabled = true;

    @Column(name = "threshold_alert_enabled", nullable = false)
    private Boolean thresholdAlertEnabled = true;

    @Column(name = "email_alert_enabled", nullable = false)
    private Boolean emailAlertEnabled = true;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }

        if (usageThresholdKl == null) {
            usageThresholdKl = new BigDecimal("100.00");
        }

        if (leakageDetectionEnabled == null) {
            leakageDetectionEnabled = true;
        }

        if (thresholdAlertEnabled == null) {
            thresholdAlertEnabled = true;
        }

        if (emailAlertEnabled == null) {
            emailAlertEnabled = true;
        }
    }
}