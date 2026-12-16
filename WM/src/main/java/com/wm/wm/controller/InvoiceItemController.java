package com.wm.wm.controller;

import com.wm.wm.entity.InvoiceItem;
import com.wm.wm.repository.InvoiceItemRepository;
import com.wm.wm.repository.InvoiceRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/invoice-items")
@CrossOrigin(origins = "http://localhost:5173")
public class InvoiceItemController {

    private final InvoiceItemRepository invoiceItemRepository;
    private final InvoiceRepository invoiceRepository;

    public InvoiceItemController(
            InvoiceItemRepository invoiceItemRepository,
            InvoiceRepository invoiceRepository
    ) {
        this.invoiceItemRepository = invoiceItemRepository;
        this.invoiceRepository = invoiceRepository;
    }

    @GetMapping("/invoice/{invoiceId}")
    public ResponseEntity<List<InvoiceItem>> getInvoiceItems(
            @PathVariable Long invoiceId,
            @RequestParam Long communityId
    ) {

        invoiceRepository
                .findByIdAndBillingCycleCommunityId(
                        invoiceId,
                        communityId
                )
                .orElseThrow(() ->
                        new RuntimeException(
                                "Invoice not found for this community."
                        )
                );

        return ResponseEntity.ok(
                invoiceItemRepository.findByInvoiceIdOrderByIdAsc(
                        invoiceId
                )
        );
    }
}