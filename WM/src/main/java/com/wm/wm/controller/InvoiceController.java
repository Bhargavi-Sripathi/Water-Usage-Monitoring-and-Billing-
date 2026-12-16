package com.wm.wm.controller;

import com.wm.wm.dto.InvoiceGenerationRequest;
import com.wm.wm.entity.Invoice;
import com.wm.wm.service.InvoiceService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.wm.wm.service.ResidentBillPdfService;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/invoices")
@CrossOrigin(origins = "http://localhost:5173")
public class InvoiceController {

    private final InvoiceService invoiceService;
    private final ResidentBillPdfService residentBillPdfService;

    public InvoiceController(
            InvoiceService invoiceService,
            ResidentBillPdfService residentBillPdfService
    ) {
        this.invoiceService =
                invoiceService;

        this.residentBillPdfService =
                residentBillPdfService;
    }

    @PostMapping("/generate")
    public ResponseEntity<?> generateInvoices(
            @RequestBody InvoiceGenerationRequest request
    ) {
        try {
            return ResponseEntity.ok(
                    invoiceService.generateInvoices(request)
            );

        } catch (RuntimeException e) {
            return handleException(e);
        }
    }

    @GetMapping
    public ResponseEntity<?> getInvoices(
            @RequestParam Long communityId
    ) {
        try {
            return ResponseEntity.ok(
                    invoiceService.getInvoices(communityId)
            );

        } catch (RuntimeException e) {
            return handleException(e);
        }
    }

    @GetMapping("/resident/{residentId}")
    public ResponseEntity<?> getResidentInvoices(
            @PathVariable Long residentId
    ) {

        try {

            return ResponseEntity.ok(
                    invoiceService.getResidentInvoices(
                            residentId
                    )
            );

        } catch (RuntimeException e) {

            return handleException(e);
        }
    }

    @GetMapping("/cycle/{billingCycleId}")
    public ResponseEntity<?> getInvoicesByCycle(
            @PathVariable Long billingCycleId,
            @RequestParam Long communityId
    ) {
        try {
            return ResponseEntity.ok(
                    invoiceService.getInvoicesByCycle(
                            communityId,
                            billingCycleId
                    )
            );

        } catch (RuntimeException e) {
            return handleException(e);
        }
    }

    @GetMapping("/{invoiceId}")
    public ResponseEntity<?> getInvoice(
            @PathVariable Long invoiceId,
            @RequestParam Long communityId
    ) {
        try {
            return ResponseEntity.ok(
                    invoiceService.getInvoice(
                            communityId,
                            invoiceId
                    )
            );

        } catch (RuntimeException e) {
            return handleException(e);
        }
    }

    private ResponseEntity<?> handleException(
            RuntimeException e
    ) {

        String message = e.getMessage();

        if (message != null &&
                (message.contains("Only community admins") ||
                        message.contains("cannot access another community"))) {

            return ResponseEntity
                    .status(HttpStatus.FORBIDDEN)
                    .body(Map.of(
                            "message",
                            message
                    ));
        }

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(Map.of(
                        "message",
                        message != null
                                ? message
                                : "Invoice operation failed"
                ));
    }

    // =====================================================
// DOWNLOAD INVOICE PDF
// =====================================================

    @GetMapping("/{invoiceId}/pdf")
    public ResponseEntity<byte[]> downloadInvoicePdf(
            @PathVariable Long invoiceId,
            @RequestParam Long communityId
    ) {

        Invoice invoice =
                invoiceService.getInvoice(
                        communityId,
                        invoiceId
                );

        if (invoice.getUser() == null ||
                invoice.getUser().getId() == null) {

            throw new RuntimeException(
                    "Invoice resident information is missing"
            );
        }

        byte[] pdf =
                residentBillPdfService.generateBillPdf(
                        invoice.getUser().getId(),
                        invoiceId
                );

        String fileName =
                invoice.getInvoiceNumber()
                        + "_"
                        + (
                        "PAID".equalsIgnoreCase(
                                invoice.getStatus()
                        )
                                ? "PAID"
                                : "UNPAID"
                )
                        + ".pdf";

        return ResponseEntity.ok()
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" +
                                fileName +
                                "\""
                )
                .contentType(
                        MediaType.APPLICATION_PDF
                )
                .body(pdf);
    }
}