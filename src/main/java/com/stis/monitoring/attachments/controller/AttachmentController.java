package com.stis.monitoring.attachments.controller;

import com.stis.monitoring.attachments.dto.AttachmentDto;
import com.stis.monitoring.attachments.service.AttachmentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
@SecurityRequirement(name = "Bearer Authentication")
@Tag(name = "Attachments", description = "File attachment endpoints")
public class AttachmentController {

    private final AttachmentService attachmentService;

    @PostMapping(value = "/visits/{visitId}/attachments", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Upload photo attachment (ENUMERATOR owner only)")
    public ResponseEntity<AttachmentDto> uploadAttachment(
            @PathVariable Long visitId,
            @RequestParam("file") MultipartFile file) {
        return ResponseEntity.status(HttpStatus.CREATED).body(attachmentService.uploadAttachment(visitId, file));
    }

    @DeleteMapping("/attachments/{id}")
    @PreAuthorize("hasAnyRole('ENUMERATOR', 'SUPERVISOR', 'ADMIN')")
    @Operation(summary = "Delete attachment (owner/SUPERVISOR/ADMIN)")
    public ResponseEntity<Void> deleteAttachment(@PathVariable Long id) {
        attachmentService.deleteAttachment(id);
        return ResponseEntity.noContent().build();
    }
}