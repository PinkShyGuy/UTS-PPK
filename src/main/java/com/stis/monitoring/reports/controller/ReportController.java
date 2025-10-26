package com.stis.monitoring.reports.controller;

import com.stis.monitoring.reports.dto.ProgressReport;
import com.stis.monitoring.reports.service.ReportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.time.Instant;

@RestController
@RequestMapping("/api/v1/reports")
@RequiredArgsConstructor
@SecurityRequirement(name = "Bearer Authentication")
@Tag(name = "Reports", description = "Progress report and export endpoints")
public class ReportController {

    private final ReportService reportService;

    @GetMapping("/surveys/{surveyId}/progress")
    @PreAuthorize("hasAnyRole('SUPERVISOR', 'ADMIN')")
    @Operation(summary = "Get progress report (SUPERVISOR/ADMIN only)")
    public ResponseEntity<ProgressReport> getProgressReport(
            @PathVariable Long surveyId,
            @RequestParam(required = false) Long areaId,
            @RequestParam(required = false) Long enumeratorId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant to) {
        return ResponseEntity.ok(reportService.getProgressReport(surveyId, areaId, enumeratorId, from, to));
    }

    @GetMapping("/surveys/{surveyId}/export")
    @PreAuthorize("hasAnyRole('SUPERVISOR', 'ADMIN')")
    @Operation(summary = "Export progress report (SUPERVISOR/ADMIN only)")
    public ResponseEntity<byte[]> exportReport(
            @PathVariable Long surveyId,
            @RequestParam(defaultValue = "csv") String format) throws IOException {

        if ("excel".equalsIgnoreCase(format) || "xlsx".equalsIgnoreCase(format)) {
            byte[] data = reportService.exportToExcel(surveyId);
            return ResponseEntity.ok()
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=progress_report_" + surveyId + ".xlsx")
                    .body(data);
        } else {
            String csv = reportService.exportToCSV(surveyId);
            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType("text/csv"))
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=progress_report_" + surveyId + ".csv")
                    .body(csv.getBytes());
        }
    }
}