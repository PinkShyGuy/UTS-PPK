package com.stis.monitoring.assignments.dto;

import com.stis.monitoring.common.enums.Priority;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AssignmentDto {
    private Long id;
    private Long surveyId;
    private String surveyCode;
    private Long sampleUnitId;
    private String sampleCode;
    private String targetName;
    private String address;
    private Long enumeratorId;
    private String enumeratorName;
    private Instant assignedAt;
    private LocalDate dueDate;
    private Priority priority;
    private String status;
    private Integer totalVisits;
    private String lastVisitStatus;
}