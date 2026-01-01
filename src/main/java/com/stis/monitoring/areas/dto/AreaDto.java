package com.stis.monitoring.areas.dto;

import com.stis.monitoring.common.enums.AreaLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AreaDto {
    private Long id;
    private String code;
    private String name;
    private String parentCode;
    private AreaLevel level;
}