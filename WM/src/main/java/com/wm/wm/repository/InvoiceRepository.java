package com.wm.wm.repository;

import com.wm.wm.entity.Invoice;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface InvoiceRepository
        extends JpaRepository<Invoice, Long> {

    List<Invoice> findByBillingCycleCommunityIdOrderByGeneratedAtDesc(
            Long communityId
    );

    List<Invoice> findByBillingCycleIdAndBillingCycleCommunityIdOrderByGeneratedAtDesc(
            Long billingCycleId,
            Long communityId
    );

    List<Invoice> findByUserIdAndBillingCycleId(
            Long userId,
            Long billingCycleId
    );

    // Required by InvoiceService
    List<Invoice> findByBillingCycleIdAndUserId(
            Long billingCycleId,
            Long userId
    );

    Optional<Invoice> findByIdAndBillingCycleCommunityId(
            Long invoiceId,
            Long communityId
    );

    boolean existsByBillingCycleIdAndUserId(
            Long billingCycleId,
            Long userId
    );
    // Resident My Bills
    List<Invoice> findByUserIdOrderByGeneratedAtDesc(
            Long userId
    );

    Optional<Invoice> findByIdAndUserId(
            Long invoiceId,
            Long userId
    );
}