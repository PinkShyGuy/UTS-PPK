package com.stis.monitoring.areas.dto;

import com.stis.monitoring.common.enums.AreaLevel;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CreateAreaRequest {
    @NotBlank(message = "Code is required")
    @Size(max = 50, message = "Code must be less than 50 characters")
    private String code;

    @NotBlank(message = "Name is required")
    @Size(max = 150, message = "Name must be less than 150 characters")
    private String name;

    @Size(max = 50, message = "Parent code must be less than 50 characters")
    private String parentCode;

    @NotNull(message = "Level is required")
    private AreaLevel level;
}