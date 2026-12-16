package com.wm.wm.repository;

import com.wm.wm.entity.SupportTicket;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SupportTicketRepository
        extends JpaRepository<SupportTicket, Long> {

    // Resident: view own tickets
    List<SupportTicket> findByRaisedByIdOrderByCreatedAtDesc(Long userId);

    // Community Admin: view community-related resident tickets
    List<SupportTicket> findByCommunityIdAndTicketTypeAndRaisedByRoleOrderByCreatedAtDesc(
            Long communityId,
            String ticketType,
            String raisedByRole
    );

    // Main Admin: view application-related tickets by role
    List<SupportTicket> findByTicketTypeAndRaisedByRoleOrderByCreatedAtDesc(
            String ticketType,
            String raisedByRole
    );

    // Community Admin: view their own application tickets
    List<SupportTicket> findByRaisedByIdAndTicketTypeOrderByCreatedAtDesc(
            Long userId,
            String ticketType
    );
}