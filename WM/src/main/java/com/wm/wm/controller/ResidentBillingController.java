package com.wm.wm.controller;

import com.wm.wm.dto.ResidentBillDetailResponse;
import com.wm.wm.dto.ResidentBillsResponse;
import com.wm.wm.service.ResidentBillPdfService;
import com.wm.wm.service.ResidentBillingService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/resident/bills")
@CrossOrigin(origins = "http://localhost:5173")
public class ResidentBillingController {

    private final ResidentBillingService residentBillingService;
    private final ResidentBillPdfService residentBillPdfService;

    public ResidentBillingController(
            ResidentBillingService residentBillingService,
            ResidentBillPdfService residentBillPdfService) {

        this.residentBillingService =
                residentBillingService;

        this.residentBillPdfService =
                residentBillPdfService;
    }

    @GetMapping
    public ResponseEntity<ResidentBillsResponse>
    getMyBills(
            @RequestParam Long userId) {

        return ResponseEntity.ok(
                residentBillingService
                        .getResidentBills(userId)
        );
    }

    @GetMapping("/{invoiceId}")
    public ResponseEntity<ResidentBillDetailResponse>
    getBillDetails(
            @PathVariable Long invoiceId,
            @RequestParam Long userId) {

        return ResponseEntity.ok(
                residentBillingService
                        .getBillDetails(
                                userId,
                                invoiceId
                        )
        );
    }

    @GetMapping("/{invoiceId}/download")
    public ResponseEntity<byte[]> downloadBill(
            @PathVariable Long invoiceId,
            @RequestParam Long userId) {

        byte[] pdf =
                residentBillPdfService.generateBillPdf(
                        userId,
                        invoiceId
                );

        return ResponseEntity.ok()
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=water-bill-" + invoiceId + ".pdf"
                )
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf);
    }
}