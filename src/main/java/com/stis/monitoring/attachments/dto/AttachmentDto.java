package com.stis.monitoring.attachments.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AttachmentDto {
    private Long id;
    private Long visitAttemptId;
    private String fileName;
    private String fileUrl;
    private String mimeType;
    private Long sizeBytes;
    private Instant uploadedAt;
}
