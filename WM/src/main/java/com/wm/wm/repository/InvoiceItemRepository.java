package com.wm.wm.repository;

import com.wm.wm.entity.InvoiceItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface InvoiceItemRepository
        extends JpaRepository<InvoiceItem, Long> {

    List<InvoiceItem> findByInvoiceIdOrderByIdAsc(
            Long invoiceId
    );

    void deleteByInvoiceId(
            Long invoiceId
    );
    List<InvoiceItem> findByInvoiceId(
            Long invoiceId
    );
}