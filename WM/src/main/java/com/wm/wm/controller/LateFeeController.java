package com.wm.wm.controller;

import com.wm.wm.entity.Invoice;
import com.wm.wm.service.LateFeeService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/late-fees")
@CrossOrigin(origins = "http://localhost:5173")
public class LateFeeController {

    private final LateFeeService lateFeeService;

    public LateFeeController(LateFeeService lateFeeService) {
        this.lateFeeService = lateFeeService;
    }

    @PostMapping("/apply/{invoiceId}")
    public ResponseEntity<Invoice> applyLateFee(
            @PathVariable Long invoiceId
    ) {

        return ResponseEntity.ok(
                lateFeeService.applyLateFee(invoiceId)
        );
    }

    @PostMapping("/apply-all")
    public ResponseEntity<Map<String, Object>> applyAll() {

        int updated =
                lateFeeService.applyLateFeesForAllInvoices();

        Map<String, Object> result = new HashMap<>();

        result.put("success", true);
        result.put("updatedInvoices", updated);

        return ResponseEntity.ok(result);
    }
}