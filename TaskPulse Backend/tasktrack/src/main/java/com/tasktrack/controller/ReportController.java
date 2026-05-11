package com.tasktrack.controller;

import com.tasktrack.dto.ApiResponse;
import com.tasktrack.dto.DashboardDtos;
import com.tasktrack.service.ReportService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/reports")
@PreAuthorize("hasRole('ADMIN')")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<DashboardDtos.ReportsData>> getReports(
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) Long projectId) {
        return ResponseEntity.ok(ApiResponse.ok("Reports fetched",
                reportService.getReports(userId, projectId)));
    }
}
