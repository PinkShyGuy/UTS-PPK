package com.stis.monitoring.users.dto;

import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UpdateUserRequest {
    @Size(max = 120, message = "Name must be less than 120 characters")
    private String name;

    @Size(max = 30, message = "Phone must be less than 30 characters")
    private String phone;

    @Size(max = 100, message = "Organization unit must be less than 100 characters")
    private String orgUnit;
}