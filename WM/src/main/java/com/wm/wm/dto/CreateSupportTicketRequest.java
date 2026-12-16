package com.wm.wm.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CreateSupportTicketRequest {

    private String ticketType;

    private String subject;

    private String description;

    private String priority;
}