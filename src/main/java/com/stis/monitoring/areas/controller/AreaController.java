package com.stis.monitoring.areas.controller;

import com.stis.monitoring.areas.dto.AreaDto;
import com.stis.monitoring.areas.dto.CreateAreaRequest;
import com.stis.monitoring.areas.service.AreaService;
import com.stis.monitoring.common.dto.PageResponse;
import com.stis.monitoring.common.enums.AreaLevel;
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
@RequestMapping("/api/v1/areas")
@RequiredArgsConstructor
@SecurityRequirement(name = "Bearer Authentication")
@Tag(name = "Areas", description = "Master area management endpoints")
public class AreaController {

    private final AreaService areaService;

    @GetMapping
    @Operation(summary = "Get all areas with filters")
    public ResponseEntity<PageResponse<AreaDto>> getAllAreas(
            @RequestParam(required = false) AreaLevel level,
            @RequestParam(required = false) String parentCode,
            @RequestParam(required = false) String q,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "code") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {
        return ResponseEntity.ok(areaService.getAllAreas(level, parentCode, q, page, size, sortBy, sortDir));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get area by ID")
    public ResponseEntity<AreaDto> getAreaById(@PathVariable Long id) {
        return ResponseEntity.ok(areaService.getAreaById(id));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Create new area (ADMIN only)")
    public ResponseEntity<AreaDto> createArea(@Valid @RequestBody CreateAreaRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(areaService.createArea(request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Update area (ADMIN only)")
    public ResponseEntity<AreaDto> updateArea(@PathVariable Long id, @Valid @RequestBody CreateAreaRequest request) {
        return ResponseEntity.ok(areaService.updateArea(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete area (ADMIN only)")
    public ResponseEntity<Void> deleteArea(@PathVariable Long id) {
        areaService.deleteArea(id);
        return ResponseEntity.noContent().build();
    }
}
