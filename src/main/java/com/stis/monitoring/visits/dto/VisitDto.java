package com.stis.monitoring.visits.dto;

import com.stis.monitoring.common.enums.VisitStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class VisitDto {
    private Long id;
    private Long assignmentId;
    private Integer visitNo;
    private Instant visitTime;
    private VisitStatus status;
    private String notes;
    private BigDecimal latitude;
    private BigDecimal longitude;
    private Long createdBy;
    private String createdByName;
    private Instant createdAt;
    private Integer attachmentCount;
}
