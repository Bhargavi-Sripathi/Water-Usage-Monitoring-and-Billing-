
package com.wm.wm.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "announcements")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Announcement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "community_id", nullable = false)
    private Community community;

    @Column(name = "title", nullable = false)
    private String title;

    @Column(name = "message", nullable = false, columnDefinition = "TEXT")
    private String message;

    @Column(name = "priority", nullable = false)
    private String priority = "INFO";

    @Column(name = "recipient_type", nullable = false)
    private String recipientType = "ALL";

    @ManyToMany
    @JoinTable(
            name = "announcement_recipients",
            joinColumns = @JoinColumn(name = "announcement_id"),
            inverseJoinColumns = @JoinColumn(name = "resident_id")
    )
    private List<User> recipients = new ArrayList<>();



    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
        if (priority == null || priority.trim().isEmpty()) {
            priority = "INFO";
        }

        if (recipientType == null || recipientType.trim().isEmpty()) {
            recipientType = "ALL";
        }
    }



}