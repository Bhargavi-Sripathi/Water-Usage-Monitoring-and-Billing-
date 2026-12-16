package com.wm.wm.repository;

import com.wm.wm.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    List<Payment> findByInvoiceIdOrderByPaymentDateDesc(Long invoiceId);

    List<Payment> findByInvoiceBillingCycleCommunityIdOrderByPaymentDateDesc(
            Long communityId
    );

    List<Payment> findByInvoiceUserIdOrderByPaymentDateDesc(
            Long userId
    );

    List<Payment> findByInvoiceBillingCycleCommunityIdAndInvoiceUserIdOrderByPaymentDateDesc(
            Long communityId,
            Long userId
    );
    boolean existsByReferenceNumber(String referenceNumber);
}