package com.stis.monitoring.samples.validator;

import org.apache.commons.csv.CSVRecord;

public class SampleCSVValidator {

    private static final String[] REQUIRED_HEADERS = {
            "sample_code", "area_code", "address", "target_name"
    };

    public static void validateHeaders(CSVRecord firstRecord) {
        for (String header : REQUIRED_HEADERS) {
            if (!firstRecord.isMapped(header)) {
                throw new IllegalArgumentException(
                        "CSV missing required column: " + header +
                                ". Required columns: sample_code, area_code, address, target_name"
                );
            }
        }
    }

    public static void validateRecord(CSVRecord record, long lineNumber) {
        String sampleCode = record.get("sample_code").trim();
        String areaCode = record.get("area_code").trim();

        if (sampleCode.isEmpty()) {
            throw new IllegalArgumentException(
                    "Line " + lineNumber + ": sample_code cannot be empty"
            );
        }

        if (areaCode.isEmpty()) {
            throw new IllegalArgumentException(
                    "Line " + lineNumber + ": area_code cannot be empty"
            );
        }

        if (sampleCode.length() > 100) {
            throw new IllegalArgumentException(
                    "Line " + lineNumber + ": sample_code too long (max 100 chars)"
            );
        }
    }
}