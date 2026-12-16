package com.wm.wm.dto;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SupportTicketResponse {

    private Long id;

    private Long raisedBy;

    private String raisedByName;

    private String raisedByRole;

    private String handledByRole;

    private Long communityId;

    private String communityName;

    private String ticketType;

    private String subject;

    private String description;

    private String priority;

    private String status;

    private String resolution;

    private Long resolvedBy;

    private String resolvedByName;

    private String resolvedByRole;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    private LocalDateTime resolvedAt;
}