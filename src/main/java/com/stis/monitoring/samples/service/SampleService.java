package com.stis.monitoring.samples.service;

import com.stis.monitoring.areas.entity.Area;
import com.stis.monitoring.areas.repository.AreaRepository;
import com.stis.monitoring.assignments.repository.AssignmentRepository;
import com.stis.monitoring.common.dto.PageResponse;
import com.stis.monitoring.common.exception.ResourceNotFoundException;
import com.stis.monitoring.samples.dto.CreateSampleRequest;
import com.stis.monitoring.samples.dto.SampleDto;
import com.stis.monitoring.samples.entity.SampleUnit;
import com.stis.monitoring.samples.repository.SampleRepository;
import com.stis.monitoring.surveys.entity.Survey;
import com.stis.monitoring.surveys.repository.SurveyRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class SampleService {

    private final SampleRepository sampleRepository;
    private final SurveyRepository surveyRepository;
    private final AreaRepository areaRepository;
    private final AssignmentRepository assignmentRepository;

    public PageResponse<SampleDto> getSamplesBySurvey(Long surveyId, Long areaId, Boolean assigned, String q,
                                                      int page, int size, String sortBy, String sortDir) {
        if (!surveyRepository.existsById(surveyId)) {
            throw new ResourceNotFoundException("Survey not found with id: " + surveyId);
        }

        Sort sort = sortDir.equalsIgnoreCase("desc") ? Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);

        Page<SampleUnit> samplePage = sampleRepository.findBySurveyWithFilters(surveyId, areaId, assigned, q, pageable);

        return new PageResponse<>(
                samplePage.getContent().stream().map(this::mapToDto).toList(),
                samplePage.getNumber(),
                samplePage.getSize(),
                samplePage.getTotalElements(),
                samplePage.getTotalPages(),
                samplePage.isLast()
        );
    }

    public SampleDto getSampleById(Long id) {
        SampleUnit sample = sampleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Sample not found with id: " + id));
        return mapToDto(sample);
    }

    @Transactional
    public SampleDto createSample(CreateSampleRequest request) {
        Survey survey = surveyRepository.findById(request.getSurveyId())
                .orElseThrow(() -> new ResourceNotFoundException("Survey not found with id: " + request.getSurveyId()));

        Area area = areaRepository.findById(request.getAreaId())
                .orElseThrow(() -> new ResourceNotFoundException("Area not found with id: " + request.getAreaId()));

        SampleUnit sample = new SampleUnit();
        sample.setSurvey(survey);
        sample.setSampleCode(request.getSampleCode());
        sample.setArea(area);
        sample.setAddress(request.getAddress());
        sample.setTargetName(request.getTargetName());

        return mapToDto(sampleRepository.save(sample));
    }

    @Transactional
    public List<SampleDto> bulkUploadSamples(Long surveyId, MultipartFile file) {
        Survey survey = surveyRepository.findById(surveyId)
                .orElseThrow(() -> new ResourceNotFoundException("Survey not found with id: " + surveyId));

        List<SampleDto> createdSamples = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8));
             CSVParser csvParser = new CSVParser(reader, CSVFormat.DEFAULT
                     .builder()
                     .setHeader()
                     .setSkipHeaderRecord(true)
                     .setTrim(true)
                     .build())) {

            for (CSVRecord record : csvParser) {
                String sampleCode = record.get("sample_code");
                String areaCode = record.get("area_code");
                String address = record.get("address");
                String targetName = record.get("target_name");

                // Find area by code
                Area area = areaRepository.findByCode(areaCode)
                        .orElseThrow(() -> new IllegalArgumentException("Area not found with code: " + areaCode));

                // Check if sample already exists
                if (sampleRepository.findBySurveyIdAndSampleCode(surveyId, sampleCode).isPresent()) {
                    log.warn("Sample already exists, skipping: {}", sampleCode);
                    continue;
                }

                SampleUnit sample = new SampleUnit();
                sample.setSurvey(survey);
                sample.setSampleCode(sampleCode);
                sample.setArea(area);
                sample.setAddress(address);
                sample.setTargetName(targetName);

                SampleUnit saved = sampleRepository.save(sample);
                createdSamples.add(mapToDto(saved));
            }

        } catch (Exception e) {
            log.error("Error parsing CSV file", e);
            throw new IllegalArgumentException("Error parsing CSV file: " + e.getMessage());
        }

        return createdSamples;
    }

    @Transactional
    public SampleDto updateSample(Long id, CreateSampleRequest request) {
        SampleUnit sample = sampleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Sample not found with id: " + id));

        Area area = areaRepository.findById(request.getAreaId())
                .orElseThrow(() -> new ResourceNotFoundException("Area not found with id: " + request.getAreaId()));

        sample.setSampleCode(request.getSampleCode());
        sample.setArea(area);
        sample.setAddress(request.getAddress());
        sample.setTargetName(request.getTargetName());

        return mapToDto(sampleRepository.save(sample));
    }

    @Transactional
    public void deleteSample(Long id) {
        if (!sampleRepository.existsById(id)) {
            throw new ResourceNotFoundException("Sample not found with id: " + id);
        }
        sampleRepository.deleteById(id);
    }

    private SampleDto mapToDto(SampleUnit sample) {
        boolean isAssigned = assignmentRepository.existsBySampleUnitId(sample.getId());

        return new SampleDto(
                sample.getId(),
                sample.getSurvey().getId(),
                sample.getSurvey().getCode(),
                sample.getSampleCode(),
                sample.getArea().getId(),
                sample.getArea().getCode(),
                sample.getArea().getName(),
                sample.getAddress(),
                sample.getTargetName(),
                isAssigned
        );
    }
}