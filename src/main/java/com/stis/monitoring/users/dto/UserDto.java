package com.stis.monitoring.users.dto;

import com.stis.monitoring.common.enums.Role;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserDto {
    private Long id;
    private String name;
    private String email;
    private Role role;
    private String phone;
    private String orgUnit;
    private Boolean isActive;
    private Instant createdAt;
}
