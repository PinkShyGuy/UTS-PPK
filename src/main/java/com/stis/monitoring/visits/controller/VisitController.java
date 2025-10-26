package com.stis.monitoring.visits.controller;

import com.stis.monitoring.visits.dto.CreateVisitRequest;
import com.stis.monitoring.visits.dto.VisitDto;
import com.stis.monitoring.visits.service.VisitService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
@SecurityRequirement(name = "Bearer Authentication")
@Tag(name = "Visits", description = "Visit attempt endpoints")
public class VisitController {

    private final VisitService visitService;

    @GetMapping("/assignments/{assignmentId}/visits")
    @Operation(summary = "Get all visits for an assignment")
    public ResponseEntity<List<VisitDto>> getVisitsByAssignment(@PathVariable Long assignmentId) {
        return ResponseEntity.ok(visitService.getVisitsByAssignment(assignmentId));
    }

    @GetMapping("/visits/{id}")
    @Operation(summary = "Get visit by ID")
    public ResponseEntity<VisitDto> getVisitById(@PathVariable Long id) {
        return ResponseEntity.ok(visitService.getVisitById(id));
    }

    @PostMapping("/assignments/{assignmentId}/visits")
    @Operation(summary = "Create new visit (ENUMERATOR owner only)")
    public ResponseEntity<VisitDto> createVisit(
            @PathVariable Long assignmentId,
            @Valid @RequestBody CreateVisitRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(visitService.createVisit(assignmentId, request));
    }
}