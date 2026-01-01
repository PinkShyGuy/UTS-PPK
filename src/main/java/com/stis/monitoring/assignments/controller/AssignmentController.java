package com.stis.monitoring.assignments.controller;

import com.stis.monitoring.assignments.dto.AssignmentDto;
import com.stis.monitoring.assignments.dto.CreateAssignmentRequest;
import com.stis.monitoring.assignments.service.AssignmentService;
import com.stis.monitoring.common.dto.PageResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/assignments")
@RequiredArgsConstructor
@SecurityRequirement(name = "Bearer Authentication")
@Tag(name = "Assignments", description = "Assignment management endpoints")
public class AssignmentController {

    private final AssignmentService assignmentService;

    @GetMapping
    @Operation(summary = "Get all assignments with filters (enumeratorId=me for own assignments)")
    public ResponseEntity<PageResponse<AssignmentDto>> getAllAssignments(
            @RequestParam(required = false) Long surveyId,
            @RequestParam(required = false) String enumeratorId,
            @RequestParam(required = false) Long areaId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {
        return ResponseEntity.ok(assignmentService.getAllAssignments(surveyId, enumeratorId, areaId, page, size, sortBy, sortDir));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get assignment by ID")
    public ResponseEntity<AssignmentDto> getAssignmentById(@PathVariable Long id) {
        return ResponseEntity.ok(assignmentService.getAssignmentById(id));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('SUPERVISOR', 'ADMIN')")
    @Operation(summary = "Create new assignment (SUPERVISOR/ADMIN only)")
    public ResponseEntity<AssignmentDto> createAssignment(@Valid @RequestBody CreateAssignmentRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(assignmentService.createAssignment(request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPERVISOR', 'ADMIN')")
    @Operation(summary = "Update assignment (SUPERVISOR/ADMIN only)")
    public ResponseEntity<AssignmentDto> updateAssignment(@PathVariable Long id, @Valid @RequestBody CreateAssignmentRequest request) {
        return ResponseEntity.ok(assignmentService.updateAssignment(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPERVISOR', 'ADMIN')")
    @Operation(summary = "Delete assignment (SUPERVISOR/ADMIN only)")
    public ResponseEntity<Void> deleteAssignment(@PathVariable Long id) {
        assignmentService.deleteAssignment(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Update assignment status (Enumerator can toggle between PENDING and COMPLETED)")
    public ResponseEntity<AssignmentDto> updateAssignmentStatus(
            @PathVariable Long id,
            @RequestParam String status) {
        return ResponseEntity.ok(assignmentService.updateAssignmentStatus(id, status));
    }
}
