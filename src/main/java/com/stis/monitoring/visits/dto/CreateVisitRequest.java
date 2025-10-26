package com.stis.monitoring.visits.dto;

import com.stis.monitoring.common.enums.VisitStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import lombok.Data;

import java.math.BigDecimal;
import java.time.Instant;

@Data
public class CreateVisitRequest {
    @NotNull(message = "Visit number is required")
    private Integer visitNo;

    @NotNull(message = "Visit time is required")
    private Instant visitTime;

    @NotNull(message = "Status is required")
    private VisitStatus status;

    private String notes;

    @DecimalMin(value = "-90.0", message = "Latitude must be between -90 and 90")
    @DecimalMax(value = "90.0", message = "Latitude must be between -90 and 90")
    private BigDecimal latitude;

    @DecimalMin(value = "-180.0", message = "Longitude must be between -180 and 180")
    @DecimalMax(value = "180.0", message = "Longitude must be between -180 and 180")
    private BigDecimal longitude;
}