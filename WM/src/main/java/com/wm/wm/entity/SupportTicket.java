package com.wm.wm.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "support_tickets")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SupportTicket {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "raised_by", nullable = false)
    private User raisedBy;

    @ManyToOne
    @JoinColumn(name = "community_id")
    private Community community;

    @Column(name = "raised_by_role", nullable = false)
    private String raisedByRole;

    @Column(name = "handled_by_role")
    private String handledByRole;

    @Column(name = "ticket_type", nullable = false)
    private String ticketType;

    @Column(name = "subject", nullable = false)
    private String subject;

    @Column(name = "description", nullable = false, columnDefinition = "TEXT")
    private String description;

    @Column(name = "priority", nullable = false)
    private String priority = "MEDIUM";

    @Column(name = "status", nullable = false)
    private String status = "OPEN";

    @Column(name = "resolution", columnDefinition = "TEXT")
    private String resolution;

    @ManyToOne
    @JoinColumn(name = "resolved_by")
    private User resolvedBy;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "resolved_at")
    private LocalDateTime resolvedAt;

    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();

        if (createdAt == null) {
            createdAt = now;
        }

        if (updatedAt == null) {
            updatedAt = now;
        }

        if (priority == null || priority.trim().isEmpty()) {
            priority = "MEDIUM";
        }

        if (status == null || status.trim().isEmpty()) {
            status = "OPEN";
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}