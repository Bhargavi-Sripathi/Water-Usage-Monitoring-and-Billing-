package com.wm.wm.service;

import com.wm.wm.dto.CreateSupportTicketRequest;
import com.wm.wm.dto.SupportTicketResponse;
import com.wm.wm.entity.SupportTicket;
import com.wm.wm.entity.User;
import com.wm.wm.repository.SupportTicketRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class SupportTicketService {

    private final SupportTicketRepository supportTicketRepository;
    private final AuthenticationService authenticationService;

    public SupportTicketService(
            SupportTicketRepository supportTicketRepository,
            AuthenticationService authenticationService
    ) {
        this.supportTicketRepository = supportTicketRepository;
        this.authenticationService = authenticationService;
    }

    // =========================================================
    // CREATE TICKET
    // =========================================================

    public SupportTicketResponse createTicket(
            CreateSupportTicketRequest request
    ) {

        User currentUser = authenticationService.getCurrentUser();

        String role = currentUser.getRole();

        if (!role.equalsIgnoreCase("RESIDENT") &&
                !role.equalsIgnoreCase("COMMUNITY_ADMIN") &&
                !role.equalsIgnoreCase("ADMIN")) {
            throw new RuntimeException(
                    "Only Resident or Community Admin can raise tickets"
            );
        }

        if (request.getTicketType() == null ||
                request.getTicketType().trim().isEmpty()) {

            throw new RuntimeException(
                    "Ticket type is required"
            );
        }

        if (!request.getTicketType().equalsIgnoreCase("COMMUNITY") &&
                !request.getTicketType().equalsIgnoreCase("APPLICATION")) {

            throw new RuntimeException(
                    "Invalid ticket type"
            );
        }

        // Community Admin can raise only APPLICATION tickets
        if ((role.equalsIgnoreCase("COMMUNITY_ADMIN") ||
                role.equalsIgnoreCase("ADMIN")) &&
                request.getTicketType().equalsIgnoreCase("COMMUNITY")) {
            throw new RuntimeException(
                    "Community Admin can raise only application-related tickets"
            );
        }

        if (request.getSubject() == null ||
                request.getSubject().trim().isEmpty()) {

            throw new RuntimeException(
                    "Subject is required"
            );
        }

        if (request.getDescription() == null ||
                request.getDescription().trim().isEmpty()) {

            throw new RuntimeException(
                    "Description is required"
            );
        }

        String priority = request.getPriority();

        if (priority == null ||
                priority.trim().isEmpty()) {

            priority = "MEDIUM";
        }

        priority = priority.toUpperCase();

        if (!priority.equals("LOW") &&
                !priority.equals("MEDIUM") &&
                !priority.equals("HIGH") &&
                !priority.equals("URGENT")) {

            throw new RuntimeException(
                    "Invalid priority"
            );
        }

        SupportTicket ticket = new SupportTicket();

        ticket.setRaisedBy(currentUser);
        ticket.setCommunity(currentUser.getCommunity());

        String ticketRole;

        if (role.equalsIgnoreCase("ADMIN") ||
                role.equalsIgnoreCase("COMMUNITY_ADMIN")) {
            ticketRole = "COMMUNITY_ADMIN";
        } else {
            ticketRole = "RESIDENT";
        }

        ticket.setRaisedByRole(ticketRole);

        String handledByRole;

        if (request.getTicketType().equalsIgnoreCase("COMMUNITY")) {
            handledByRole = "COMMUNITY_ADMIN";
        } else {
            handledByRole = "MAIN_ADMIN";
        }

        ticket.setHandledByRole(handledByRole);

        ticket.setTicketType(
                request.getTicketType().toUpperCase()
        );

        ticket.setSubject(
                request.getSubject().trim()
        );

        ticket.setDescription(
                request.getDescription().trim()
        );

        ticket.setPriority(priority);
        ticket.setStatus("OPEN");

        ticket.setCreatedAt(LocalDateTime.now());
        ticket.setUpdatedAt(LocalDateTime.now());

        SupportTicket savedTicket =
                supportTicketRepository.save(ticket);

        return convertToResponse(savedTicket);
    }


    // =========================================================
    // RESIDENT - VIEW OWN TICKETS
    // =========================================================

    public List<SupportTicketResponse> getResidentTickets() {

        User currentUser =
                authenticationService.getCurrentUser();

        if (!currentUser.getRole()
                .equalsIgnoreCase("RESIDENT")) {

            throw new RuntimeException(
                    "Only residents can access this"
            );
        }

        return supportTicketRepository
                .findByRaisedByIdOrderByCreatedAtDesc(
                        currentUser.getId()
                )
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }


    // =========================================================
    // COMMUNITY ADMIN - VIEW RESIDENT COMMUNITY TICKETS
    // =========================================================

    public List<SupportTicketResponse>
    getCommunityAdminResidentTickets() {

        User currentUser =
                authenticationService.getCurrentUser();

        if (!currentUser.getRole()
                .equalsIgnoreCase("COMMUNITY_ADMIN") &&
                !currentUser.getRole()
                        .equalsIgnoreCase("ADMIN")) {

            throw new RuntimeException(
                    "Only Community Admin can access resident tickets"
            );
        }

        if (currentUser.getCommunity() == null) {

            throw new RuntimeException(
                    "Community Admin is not assigned to a community"
            );
        }

        Long communityId =
                currentUser.getCommunity().getId();

        return supportTicketRepository
                .findByCommunityIdAndTicketTypeAndRaisedByRoleOrderByCreatedAtDesc(
                        communityId,
                        "COMMUNITY",
                        "RESIDENT"
                )
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }


    // =========================================================
    // COMMUNITY ADMIN - VIEW OWN APPLICATION TICKETS
    // =========================================================

    public List<SupportTicketResponse>
    getCommunityAdminOwnTickets() {

        User currentUser =
                authenticationService.getCurrentUser();

        if (!currentUser.getRole()
                .equalsIgnoreCase("COMMUNITY_ADMIN") &&
                !currentUser.getRole()
                        .equalsIgnoreCase("ADMIN")) {

            throw new RuntimeException(
                    "Only Community Admin can access this"
            );
        }

        return supportTicketRepository
                .findByRaisedByIdAndTicketTypeOrderByCreatedAtDesc(
                        currentUser.getId(),
                        "APPLICATION"
                )
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }


    // =========================================================
    // MAIN ADMIN - VIEW ALL APPLICATION TICKETS
    // =========================================================

    public List<SupportTicketResponse>
    getMainAdminApplicationTickets() {

        User currentUser =
                authenticationService.getCurrentUser();

        if (!currentUser.getRole()
                .equalsIgnoreCase("MAIN_ADMIN")) {

            throw new RuntimeException(
                    "Only Main Admin can access application tickets"
            );
        }

        List<SupportTicket> residentTickets =
                supportTicketRepository
                        .findByTicketTypeAndRaisedByRoleOrderByCreatedAtDesc(
                                "APPLICATION",
                                "RESIDENT"
                        );

        List<SupportTicket> communityAdminTickets =
                supportTicketRepository
                        .findByTicketTypeAndRaisedByRoleOrderByCreatedAtDesc(
                                "APPLICATION",
                                "COMMUNITY_ADMIN"
                        );

        residentTickets.addAll(communityAdminTickets);

        return residentTickets
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }


    // =========================================================
    // GET SINGLE TICKET
    // =========================================================

    public SupportTicketResponse getTicketById(Long ticketId) {

        User currentUser =
                authenticationService.getCurrentUser();

        SupportTicket ticket =
                supportTicketRepository.findById(ticketId)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Support ticket not found"
                                ));

        String role = currentUser.getRole();

        // Resident can see only own tickets
        if (role.equalsIgnoreCase("RESIDENT")) {

            if (!ticket.getRaisedBy().getId()
                    .equals(currentUser.getId())) {

                throw new RuntimeException(
                        "You are not authorized to view this ticket"
                );
            }

            return convertToResponse(ticket);
        }

        // Community Admin can see community resident ticket
        if (role.equalsIgnoreCase("COMMUNITY_ADMIN") ||
                role.equalsIgnoreCase("ADMIN")) {

            if (currentUser.getCommunity() == null ||
                    ticket.getCommunity() == null ||
                    !ticket.getCommunity().getId()
                            .equals(currentUser.getCommunity().getId())) {

                throw new RuntimeException(
                        "You are not authorized to view this ticket"
                );
            }

            if (ticket.getTicketType()
                    .equalsIgnoreCase("COMMUNITY") &&
                    ticket.getRaisedByRole()
                            .equalsIgnoreCase("RESIDENT")) {

                return convertToResponse(ticket);
            }

            if (ticket.getRaisedBy().getId()
                    .equals(currentUser.getId())) {

                return convertToResponse(ticket);
            }

            throw new RuntimeException(
                    "You are not authorized to view this ticket"
            );
        }

        // Main Admin can see application tickets
        if (role.equalsIgnoreCase("MAIN_ADMIN")) {

            if (!ticket.getTicketType()
                    .equalsIgnoreCase("APPLICATION")) {

                throw new RuntimeException(
                        "Main Admin can access only application tickets"
                );
            }

            return convertToResponse(ticket);
        }

        throw new RuntimeException(
                "You are not authorized to view this ticket"
        );
    }


    // =========================================================
    // UPDATE / RESOLVE TICKET
    // =========================================================

    public SupportTicketResponse updateTicket(
            Long ticketId,
            String status,
            String resolution
    ) {

        User currentUser =
                authenticationService.getCurrentUser();

        SupportTicket ticket =
                supportTicketRepository.findById(ticketId)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Support ticket not found"
                                ));

        String role = currentUser.getRole();

        // -----------------------------------------------------
        // COMMUNITY ADMIN
        // -----------------------------------------------------

        if (role.equalsIgnoreCase("COMMUNITY_ADMIN") ||
                role.equalsIgnoreCase("ADMIN")) {

            if (currentUser.getCommunity() == null ||
                    ticket.getCommunity() == null ||
                    !ticket.getCommunity().getId()
                            .equals(currentUser.getCommunity().getId())) {

                throw new RuntimeException(
                        "You are not authorized to update this ticket"
                );
            }

            if (!ticket.getTicketType()
                    .equalsIgnoreCase("COMMUNITY") ||
                    !ticket.getRaisedByRole()
                            .equalsIgnoreCase("RESIDENT")) {

                throw new RuntimeException(
                        "Community Admin can resolve only resident community tickets"
                );
            }
        }

        // -----------------------------------------------------
        // MAIN ADMIN
        // -----------------------------------------------------

        else if (role.equalsIgnoreCase("MAIN_ADMIN")) {

            if (!ticket.getTicketType()
                    .equalsIgnoreCase("APPLICATION")) {

                throw new RuntimeException(
                        "Main Admin can resolve only application tickets"
                );
            }
        }

        else {

            throw new RuntimeException(
                    "You are not authorized to update tickets"
            );
        }

        // -----------------------------------------------------
        // STATUS VALIDATION
        // -----------------------------------------------------

        if (status == null ||
                status.trim().isEmpty()) {

            throw new RuntimeException(
                    "Status is required"
            );
        }

        status = status.toUpperCase();

        if (!status.equals("OPEN") &&
                !status.equals("IN_PROGRESS") &&
                !status.equals("RESOLVED")) {

            throw new RuntimeException(
                    "Invalid ticket status"
            );
        }

        // Resolution required when resolving
        if (status.equals("RESOLVED")) {

            if (resolution == null ||
                    resolution.trim().isEmpty()) {

                throw new RuntimeException(
                        "Resolution is required when resolving a ticket"
                );
            }

            ticket.setResolution(
                    resolution.trim()
            );

            ticket.setResolvedBy(currentUser);

            ticket.setResolvedAt(
                    LocalDateTime.now()
            );
        }

        else {

            ticket.setResolution(null);
            ticket.setResolvedBy(null);
            ticket.setResolvedAt(null);
        }

        ticket.setStatus(status);
        ticket.setUpdatedAt(LocalDateTime.now());

        SupportTicket updatedTicket =
                supportTicketRepository.save(ticket);

        return convertToResponse(updatedTicket);
    }


    // =========================================================
    // ENTITY → RESPONSE DTO
    // =========================================================

    private SupportTicketResponse convertToResponse(
            SupportTicket ticket
    ) {

        SupportTicketResponse response =
                new SupportTicketResponse();

        response.setId(ticket.getId());

        if (ticket.getRaisedBy() != null) {

            response.setRaisedBy(
                    ticket.getRaisedBy().getId()
            );

            response.setRaisedByName(
                    ticket.getRaisedBy().getFullName()
            );
        }

        response.setRaisedByRole(
                ticket.getRaisedByRole()
        );
        response.setHandledByRole(
                ticket.getHandledByRole()
        );

        if (ticket.getCommunity() != null) {

            response.setCommunityId(
                    ticket.getCommunity().getId()
            );

            response.setCommunityName(
                    ticket.getCommunity()
                            .getCommunityName()
            );
        }

        response.setTicketType(
                ticket.getTicketType()
        );

        response.setSubject(
                ticket.getSubject()
        );

        response.setDescription(
                ticket.getDescription()
        );

        response.setPriority(
                ticket.getPriority()
        );

        response.setStatus(
                ticket.getStatus()
        );

        response.setResolution(
                ticket.getResolution()
        );

        if (ticket.getResolvedBy() != null) {

            response.setResolvedBy(
                    ticket.getResolvedBy().getId()
            );

            response.setResolvedByName(
                    ticket.getResolvedBy().getFullName()
            );

            response.setResolvedByRole(
                    ticket.getResolvedBy().getRole()
            );
            String resolvedRole =
                    ticket.getResolvedBy().getRole();

            if ("ADMIN".equalsIgnoreCase(resolvedRole)) {
                resolvedRole = "COMMUNITY_ADMIN";
            }

            response.setResolvedByRole(resolvedRole);
        }

        response.setCreatedAt(
                ticket.getCreatedAt()
        );

        response.setUpdatedAt(
                ticket.getUpdatedAt()
        );

        response.setResolvedAt(
                ticket.getResolvedAt()
        );

        return response;
    }
}