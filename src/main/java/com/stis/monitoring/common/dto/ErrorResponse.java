package com.stis.monitoring.common.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ErrorResponse {
    private Instant timestamp;
    private String path;
    private String error;
    private String message;
    private String code;

    public ErrorResponse(String path, String error, String message, String code) {
        this.timestamp = Instant.now();
        this.path = path;
        this.error = error;
        this.message = message;
        this.code = code;
    }
}