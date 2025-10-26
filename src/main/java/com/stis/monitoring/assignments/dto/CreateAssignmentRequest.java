package com.stis.monitoring.assignments.dto;

import com.stis.monitoring.common.enums.Priority;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

@Data
public class CreateAssignmentRequest {
    @NotNull(message = "Survey ID is required")
    private Long surveyId;

    @NotNull(message = "Sample unit ID is required")
    private Long sampleUnitId;

    @NotNull(message = "Enumerator ID is required")
    private Long enumeratorId;

    private LocalDate dueDate;

    private Priority priority = Priority.MEDIUM;
}