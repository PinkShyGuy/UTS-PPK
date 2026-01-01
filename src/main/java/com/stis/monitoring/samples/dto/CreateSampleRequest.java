package com.stis.monitoring.samples.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CreateSampleRequest {
    @NotNull(message = "Survey ID is required")
    private Long surveyId;

    @NotBlank(message = "Sample code is required")
    @Size(max = 100, message = "Sample code must be less than 100 characters")
    private String sampleCode;

    @NotBlank(message = "Area code is required")
    @Size(max = 50, message = "Area code must be less than 50 characters")
    private String areaCode;

    @Size(max = 255, message = "Address must be less than 255 characters")
    private String address;

    @Size(max = 150, message = "Target name must be less than 150 characters")
    private String targetName;
}