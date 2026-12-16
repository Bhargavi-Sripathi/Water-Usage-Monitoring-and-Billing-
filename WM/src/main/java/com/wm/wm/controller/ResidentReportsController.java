package com.wm.wm.controller;

import com.wm.wm.dto.ResidentReportsResponse;
import com.wm.wm.service.ResidentReportsService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/resident/reports")
@CrossOrigin(origins = "http://localhost:5173")
public class ResidentReportsController {

    private final ResidentReportsService residentReportsService;

    public ResidentReportsController(
            ResidentReportsService residentReportsService
    ) {

        this.residentReportsService =
                residentReportsService;
    }

    // =========================================================
    // GET MY REPORTS
    // =========================================================

    @GetMapping
    public ResponseEntity<?> getMyReports() {

        try {

            ResidentReportsResponse response =
                    residentReportsService
                            .getMyReports();

            return ResponseEntity.ok(
                    response
            );

        } catch (RuntimeException e) {

            return ResponseEntity
                    .status(403)
                    .body(
                            java.util.Map.of(
                                    "message",
                                    e.getMessage()
                            )
                    );
        }
    }

    // =========================================================
// DOWNLOAD OVERALL RESIDENT REPORT PDF
// =========================================================

    @GetMapping("/pdf")
    public ResponseEntity<?> downloadOverallReportPdf() {

        try {

            byte[] pdf =
                    residentReportsService
                            .generateOverallResidentReportPdf();

            return ResponseEntity
                    .ok()
                    .header(
                            "Content-Type",
                            "application/pdf"
                    )
                    .header(
                            "Content-Disposition",
                            "attachment; filename=water-master-resident-report.pdf"
                    )
                    .body(pdf);

        } catch (RuntimeException e) {

            return ResponseEntity
                    .status(403)
                    .body(
                            java.util.Map.of(
                                    "message",
                                    e.getMessage()
                            )
                    );
        }
    }
}