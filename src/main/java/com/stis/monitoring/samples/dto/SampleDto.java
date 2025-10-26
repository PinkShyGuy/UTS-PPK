package com.stis.monitoring.samples.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SampleDto {
    private Long id;
    private Long surveyId;
    private String surveyCode;
    private String sampleCode;
    private Long areaId;
    private String areaCode;
    private String areaName;
    private String address;
    private String targetName;
    private Boolean assigned;
}