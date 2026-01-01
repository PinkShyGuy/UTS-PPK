package com.stis.monitoring.samples.controller;

import com.stis.monitoring.common.dto.PageResponse;
import com.stis.monitoring.samples.dto.CreateSampleRequest;
import com.stis.monitoring.samples.dto.SampleDto;
import com.stis.monitoring.samples.service.SampleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
@SecurityRequirement(name = "Bearer Authentication")
@Tag(name = "Samples", description = "Sample unit management endpoints")
public class SampleController {

    private final SampleService sampleService;

    @GetMapping("/surveys/{surveyId}/samples")
    @Operation(summary = "Get samples by survey with filters")
    public ResponseEntity<PageResponse<SampleDto>> getSamplesBySurvey(
            @PathVariable Long surveyId,
            @RequestParam(required = false) String areaCode,
            @RequestParam(required = false) Boolean assigned,
            @RequestParam(required = false) String q,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {
        return ResponseEntity.ok(sampleService.getSamplesBySurvey(surveyId, areaCode, assigned, q, page, size, sortBy, sortDir));
    }

    @GetMapping("/samples/{id}")
    @Operation(summary = "Get sample by ID")
    public ResponseEntity<SampleDto> getSampleById(@PathVariable Long id) {
        return ResponseEntity.ok(sampleService.getSampleById(id));
    }

    @PostMapping("/samples")
    @PreAuthorize("hasAnyRole('SUPERVISOR', 'ADMIN')")
    @Operation(summary = "Create a new sample (SUPERVISOR/ADMIN only)")
    public ResponseEntity<SampleDto> createSample(@Valid @RequestBody CreateSampleRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(sampleService.createSample(request));
    }

    @PostMapping(value = "/surveys/{surveyId}/samples", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAnyRole('SUPERVISOR', 'ADMIN')")
    @Operation(summary = "Bulk upload samples from CSV (SUPERVISOR/ADMIN only)")
    public ResponseEntity<List<SampleDto>> bulkUploadSamples(
            @PathVariable Long surveyId,
            @RequestParam("file") MultipartFile file) {

        if (file.isEmpty()) {
            throw new IllegalArgumentException("File is empty");
        }

        if (!file.getOriginalFilename().endsWith(".csv")) {
            throw new IllegalArgumentException("Only CSV files are allowed");
        }

        return ResponseEntity.status(HttpStatus.CREATED).body(sampleService.bulkUploadSamples(surveyId, file));
    }

    @PutMapping("/samples/{id}")
    @PreAuthorize("hasAnyRole('SUPERVISOR', 'ADMIN')")
    @Operation(summary = "Update sample (SUPERVISOR/ADMIN only)")
    public ResponseEntity<SampleDto> updateSample(@PathVariable Long id, @Valid @RequestBody CreateSampleRequest request) {
        return ResponseEntity.ok(sampleService.updateSample(id, request));
    }

    @DeleteMapping("/samples/{id}")
    @PreAuthorize("hasAnyRole('SUPERVISOR', 'ADMIN')")
    @Operation(summary = "Delete sample (SUPERVISOR/ADMIN only)")
    public ResponseEntity<Void> deleteSample(@PathVariable Long id) {
        sampleService.deleteSample(id);
        return ResponseEntity.noContent().build();
    }
}