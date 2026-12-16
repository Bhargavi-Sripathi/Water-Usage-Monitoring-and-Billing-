package com.wm.wm.controller;

import com.wm.wm.service.InvoiceMigrationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/invoice-migration")
public class InvoiceMigrationController {

    private final InvoiceMigrationService invoiceMigrationService;

    public InvoiceMigrationController(
            InvoiceMigrationService invoiceMigrationService
    ) {
        this.invoiceMigrationService = invoiceMigrationService;
    }

    @PostMapping("/run")
    public ResponseEntity<String> runMigration() {

        invoiceMigrationService.migrateExistingInvoices();

        return ResponseEntity.ok(
                "Existing invoices migrated successfully."
        );
    }
}