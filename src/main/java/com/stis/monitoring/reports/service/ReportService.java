package com.stis.monitoring.reports.service;

import com.stis.monitoring.assignments.entity.Assignment;
import com.stis.monitoring.assignments.repository.AssignmentRepository;
import com.stis.monitoring.common.enums.VisitStatus;
import com.stis.monitoring.common.exception.ResourceNotFoundException;
import com.stis.monitoring.reports.dto.ProgressReport;
import com.stis.monitoring.samples.entity.SampleUnit;
import com.stis.monitoring.surveys.entity.Survey;
import com.stis.monitoring.surveys.repository.SurveyRepository;
import com.stis.monitoring.visits.entity.VisitAttempt;
import com.stis.monitoring.visits.repository.VisitRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVPrinter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.StringWriter;
import java.time.Instant;
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class ReportService {

    private final SurveyRepository surveyRepository;
    private final AssignmentRepository assignmentRepository;
    private final VisitRepository visitRepository;

    public ProgressReport getProgressReport(Long surveyId, Long areaId, Long enumeratorId,
                                            Instant from, Instant to) {
        Survey survey = surveyRepository.findById(surveyId)
                .orElseThrow(() -> new ResourceNotFoundException("Survey not found with id: " + surveyId));

        List<Assignment> assignments = assignmentRepository.findBySurveyId(surveyId);

        if (areaId != null) {
            assignments = assignments.stream()
                    .filter(a -> a.getSampleUnit().getArea().getId().equals(areaId))
                    .toList();
        }

        if (enumeratorId != null) {
            assignments = assignments.stream()
                    .filter(a -> a.getEnumerator().getId().equals(enumeratorId))
                    .toList();
        }

        int totalSamples = assignments.size();
        int visited = 0;
        int completed = 0;

        Map<Long, ProgressReport.AreaProgress> areaMap = new HashMap<>();
        Map<Long, ProgressReport.EnumeratorProgress> enumeratorMap = new HashMap<>();

        for (Assignment assignment : assignments) {
            List<VisitAttempt> visits = visitRepository.findByAssignmentIdOrderByVisitNoAsc(assignment.getId());

            if (from != null || to != null) {
                visits = visits.stream()
                        .filter(v -> {
                            boolean afterStart = from == null || !v.getVisitTime().isBefore(from);
                            boolean beforeEnd = to == null || !v.getVisitTime().isAfter(to);
                            return afterStart && beforeEnd;
                        })
                        .toList();
            }

            boolean hasVisit = !visits.isEmpty();
            boolean isCompleted = visits.stream()
                    .anyMatch(v -> v.getStatus() == VisitStatus.COMPLETED);

            if (hasVisit) visited++;
            if (isCompleted) completed++;

            // Area progress
            SampleUnit sample = assignment.getSampleUnit();
            Long aId = sample.getArea().getId();
            areaMap.computeIfAbsent(aId, k -> new ProgressReport.AreaProgress(
                    aId, sample.getArea().getCode(), sample.getArea().getName(), 0, 0
            ));
            areaMap.get(aId).setTotal(areaMap.get(aId).getTotal() + 1);
            if (isCompleted) {
                areaMap.get(aId).setCompleted(areaMap.get(aId).getCompleted() + 1);
            }

            // Enumerator progress
            Long eId = assignment.getEnumerator().getId();
            enumeratorMap.computeIfAbsent(eId, k -> new ProgressReport.EnumeratorProgress(
                    eId, assignment.getEnumerator().getName(), 0, 0
            ));
            enumeratorMap.get(eId).setAssigned(enumeratorMap.get(eId).getAssigned() + 1);
            if (isCompleted) {
                enumeratorMap.get(eId).setCompleted(enumeratorMap.get(eId).getCompleted() + 1);
            }
        }

        double completionRate = totalSamples > 0 ? (double) completed / totalSamples : 0.0;

        ProgressReport.Summary summary = new ProgressReport.Summary(
                totalSamples, visited, completed, completionRate
        );

        return new ProgressReport(
                surveyId,
                survey.getCode(),
                summary,
                new ArrayList<>(areaMap.values()),
                new ArrayList<>(enumeratorMap.values())
        );
    }

    public String exportToCSV(Long surveyId) throws IOException {
        ProgressReport report = getProgressReport(surveyId, null, null, null, null);

        StringWriter writer = new StringWriter();
        try (CSVPrinter printer = new CSVPrinter(writer, CSVFormat.DEFAULT
                .builder()
                .setHeader("Survey Code", "Total Samples", "Visited", "Completed", "Completion Rate")
                .build())) {

            printer.printRecord(
                    report.getSurveyCode(),
                    report.getSummary().getTotalSamples(),
                    report.getSummary().getVisited(),
                    report.getSummary().getCompleted(),
                    String.format("%.2f%%", report.getSummary().getCompletionRate() * 100)
            );

            printer.println();
            printer.printRecord("Area Code", "Area Name", "Total", "Completed");

            for (ProgressReport.AreaProgress area : report.getByArea()) {
                printer.printRecord(
                        area.getAreaCode(),
                        area.getName(),
                        area.getTotal(),
                        area.getCompleted()
                );
            }

            printer.println();
            printer.printRecord("Enumerator ID", "Enumerator Name", "Assigned", "Completed");

            for (ProgressReport.EnumeratorProgress enumerator : report.getByEnumerator()) {
                printer.printRecord(
                        enumerator.getId(),
                        enumerator.getName(),
                        enumerator.getAssigned(),
                        enumerator.getCompleted()
                );
            }
        }

        return writer.toString();
    }

    public byte[] exportToExcel(Long surveyId) throws IOException {
        ProgressReport report = getProgressReport(surveyId, null, null, null, null);

        try (Workbook workbook = new XSSFWorkbook();
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {

            // Summary sheet
            Sheet summarySheet = workbook.createSheet("Summary");
            Row headerRow = summarySheet.createRow(0);
            headerRow.createCell(0).setCellValue("Survey Code");
            headerRow.createCell(1).setCellValue("Total Samples");
            headerRow.createCell(2).setCellValue("Visited");
            headerRow.createCell(3).setCellValue("Completed");
            headerRow.createCell(4).setCellValue("Completion Rate");

            Row dataRow = summarySheet.createRow(1);
            dataRow.createCell(0).setCellValue(report.getSurveyCode());
            dataRow.createCell(1).setCellValue(report.getSummary().getTotalSamples());
            dataRow.createCell(2).setCellValue(report.getSummary().getVisited());
            dataRow.createCell(3).setCellValue(report.getSummary().getCompleted());
            dataRow.createCell(4).setCellValue(String.format("%.2f%%", report.getSummary().getCompletionRate() * 100));

            // Area sheet
            Sheet areaSheet = workbook.createSheet("By Area");
            Row areaHeader = areaSheet.createRow(0);
            areaHeader.createCell(0).setCellValue("Area Code");
            areaHeader.createCell(1).setCellValue("Area Name");
            areaHeader.createCell(2).setCellValue("Total");
            areaHeader.createCell(3).setCellValue("Completed");

            int areaRowNum = 1;
            for (ProgressReport.AreaProgress area : report.getByArea()) {
                Row row = areaSheet.createRow(areaRowNum++);
                row.createCell(0).setCellValue(area.getAreaCode());
                row.createCell(1).setCellValue(area.getName());
                row.createCell(2).setCellValue(area.getTotal());
                row.createCell(3).setCellValue(area.getCompleted());
            }

            // Enumerator sheet
            Sheet enumSheet = workbook.createSheet("By Enumerator");
            Row enumHeader = enumSheet.createRow(0);
            enumHeader.createCell(0).setCellValue("Enumerator ID");
            enumHeader.createCell(1).setCellValue("Enumerator Name");
            enumHeader.createCell(2).setCellValue("Assigned");
            enumHeader.createCell(3).setCellValue("Completed");

            int enumRowNum = 1;
            for (ProgressReport.EnumeratorProgress enumerator : report.getByEnumerator()) {
                Row row = enumSheet.createRow(enumRowNum++);
                row.createCell(0).setCellValue(enumerator.getId());
                row.createCell(1).setCellValue(enumerator.getName());
                row.createCell(2).setCellValue(enumerator.getAssigned());
                row.createCell(3).setCellValue(enumerator.getCompleted());
            }

            workbook.write(out);
            return out.toByteArray();
        }
    }
}