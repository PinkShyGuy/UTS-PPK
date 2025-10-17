package com.stis.monitoring.surveys.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SurveyDto {
    private Long id;
    private String code;
    private String name;
    private LocalDate periodStart;
    private LocalDate periodEnd;
    private String description;
    private Long createdBy;
    private String createdByName;
    private Instant createdAt;
}
