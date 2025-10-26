package com.stis.monitoring.reports.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProgressReport {
    private Long surveyId;
    private String surveyCode;
    private Summary summary;
    private List<AreaProgress> byArea;
    private List<EnumeratorProgress> byEnumerator;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Summary {
        private int totalSamples;
        private int visited;
        private int completed;
        private double completionRate;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AreaProgress {
        private Long areaId;
        private String areaCode;
        private String name;
        private int total;
        private int completed;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class EnumeratorProgress {
        private Long id;
        private String name;
        private int assigned;
        private int completed;
    }
}