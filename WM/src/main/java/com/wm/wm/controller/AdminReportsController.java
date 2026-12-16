package com.wm.wm.controller;

import com.wm.wm.dto.AdminReportsResponse;
import com.wm.wm.service.AdminReportsService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/reports")
public class AdminReportsController {

    private final AdminReportsService adminReportsService;

    public AdminReportsController(
            AdminReportsService adminReportsService
    ) {
        this.adminReportsService = adminReportsService;
    }

    @GetMapping
    public ResponseEntity<AdminReportsResponse> getAdminReports() {

        AdminReportsResponse response =
                adminReportsService.getAdminReports();

        return ResponseEntity.ok(response);
    }
}