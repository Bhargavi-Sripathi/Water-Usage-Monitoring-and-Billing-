package com.wm.wm.controller;

import com.wm.wm.dto.CreateSupportTicketRequest;
import com.wm.wm.dto.SupportTicketResponse;
import com.wm.wm.service.SupportTicketService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/support-tickets")
public class SupportTicketController {

    private final SupportTicketService supportTicketService;

    public SupportTicketController(
            SupportTicketService supportTicketService
    ) {
        this.supportTicketService = supportTicketService;
    }


    // =========================================================
    // CREATE TICKET
    // =========================================================

    @PostMapping
    public ResponseEntity<?> createTicket(
            @RequestBody CreateSupportTicketRequest request
    ) {

        try {

            SupportTicketResponse response =
                    supportTicketService.createTicket(request);

            return ResponseEntity.ok(response);

        } catch (RuntimeException e) {

            return ResponseEntity
                    .badRequest()
                    .body(e.getMessage());
        }
    }


    // =========================================================
    // RESIDENT - OWN TICKETS
    // =========================================================

    @GetMapping("/resident")
    public ResponseEntity<?> getResidentTickets() {

        try {

            List<SupportTicketResponse> tickets =
                    supportTicketService.getResidentTickets();

            return ResponseEntity.ok(tickets);

        } catch (RuntimeException e) {

            return ResponseEntity
                    .status(403)
                    .body(e.getMessage());
        }
    }


    // =========================================================
    // COMMUNITY ADMIN - RESIDENT TICKETS
    // =========================================================

    @GetMapping("/community-admin/residents")
    public ResponseEntity<?> getCommunityAdminResidentTickets() {

        try {

            List<SupportTicketResponse> tickets =
                    supportTicketService
                            .getCommunityAdminResidentTickets();

            return ResponseEntity.ok(tickets);

        } catch (RuntimeException e) {

            return ResponseEntity
                    .status(403)
                    .body(e.getMessage());
        }
    }


    // =========================================================
    // COMMUNITY ADMIN - OWN APPLICATION TICKETS
    // =========================================================

    @GetMapping("/community-admin/my-tickets")
    public ResponseEntity<?> getCommunityAdminOwnTickets() {

        try {

            List<SupportTicketResponse> tickets =
                    supportTicketService
                            .getCommunityAdminOwnTickets();

            return ResponseEntity.ok(tickets);

        } catch (RuntimeException e) {

            return ResponseEntity
                    .status(403)
                    .body(e.getMessage());
        }
    }


    // =========================================================
    // MAIN ADMIN - ALL APPLICATION TICKETS
    // =========================================================

    @GetMapping("/main-admin")
    public ResponseEntity<?> getMainAdminApplicationTickets() {

        try {

            List<SupportTicketResponse> tickets =
                    supportTicketService
                            .getMainAdminApplicationTickets();

            return ResponseEntity.ok(tickets);

        } catch (RuntimeException e) {

            return ResponseEntity
                    .status(403)
                    .body(e.getMessage());
        }
    }


    // =========================================================
    // GET SINGLE TICKET
    // =========================================================

    @GetMapping("/{ticketId}")
    public ResponseEntity<?> getTicketById(
            @PathVariable Long ticketId
    ) {

        try {

            SupportTicketResponse response =
                    supportTicketService
                            .getTicketById(ticketId);

            return ResponseEntity.ok(response);

        } catch (RuntimeException e) {

            return ResponseEntity
                    .status(403)
                    .body(e.getMessage());
        }
    }


    // =========================================================
    // UPDATE / RESOLVE TICKET
    // =========================================================

    @PutMapping("/{ticketId}")
    public ResponseEntity<?> updateTicket(
            @PathVariable Long ticketId,
            @RequestParam String status,
            @RequestParam(required = false) String resolution
    ) {

        try {

            SupportTicketResponse response =
                    supportTicketService.updateTicket(
                            ticketId,
                            status,
                            resolution
                    );

            return ResponseEntity.ok(response);

        } catch (RuntimeException e) {

            return ResponseEntity
                    .status(403)
                    .body(e.getMessage());
        }
    }
}