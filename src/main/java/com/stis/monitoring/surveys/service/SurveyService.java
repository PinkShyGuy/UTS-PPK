package com.stis.monitoring.surveys.service;

import com.stis.monitoring.common.dto.PageResponse;
import com.stis.monitoring.common.exception.ResourceNotFoundException;
import com.stis.monitoring.surveys.dto.CreateSurveyRequest;
import com.stis.monitoring.surveys.dto.SurveyDto;
import com.stis.monitoring.surveys.entity.Survey;
import com.stis.monitoring.surveys.repository.SurveyRepository;
import com.stis.monitoring.users.entity.User;
import com.stis.monitoring.users.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class SurveyService {

    private final SurveyRepository surveyRepository;
    private final UserRepository userRepository;

    public PageResponse<SurveyDto> getAllSurveys(String code, Boolean active, String q, int page, int size, String sortBy, String sortDir) {
        Sort sort = sortDir.equalsIgnoreCase("desc") ? Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);

        Page<Survey> surveyPage = surveyRepository.findByFilters(code, active, q, pageable);

        return new PageResponse<>(
                surveyPage.getContent().stream().map(this::mapToDto).toList(),
                surveyPage.getNumber(),
                surveyPage.getSize(),
                surveyPage.getTotalElements(),
                surveyPage.getTotalPages(),
                surveyPage.isLast()
        );
    }

    public SurveyDto getSurveyById(Long id) {
        Survey survey = surveyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Survey not found with id: " + id));
        return mapToDto(survey);
    }

    @Transactional
    public SurveyDto createSurvey(CreateSurveyRequest request) {
        if (surveyRepository.existsByCode(request.getCode())) {
            throw new IllegalArgumentException("Survey code already exists: " + request.getCode());
        }

        if (request.getPeriodEnd().isBefore(request.getPeriodStart())) {
            throw new IllegalArgumentException("Period end must be after period start");
        }

        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User currentUser = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Survey survey = new Survey();
        survey.setCode(request.getCode());
        survey.setName(request.getName());
        survey.setPeriodStart(request.getPeriodStart());
        survey.setPeriodEnd(request.getPeriodEnd());
        survey.setDescription(request.getDescription());
        survey.setCreatedBy(currentUser);

        return mapToDto(surveyRepository.save(survey));
    }

    @Transactional
    public SurveyDto updateSurvey(Long id, CreateSurveyRequest request) {
        Survey survey = surveyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Survey not found with id: " + id));

        if (!survey.getCode().equals(request.getCode()) && surveyRepository.existsByCode(request.getCode())) {
            throw new IllegalArgumentException("Survey code already exists: " + request.getCode());
        }

        if (request.getPeriodEnd().isBefore(request.getPeriodStart())) {
            throw new IllegalArgumentException("Period end must be after period start");
        }

        survey.setCode(request.getCode());
        survey.setName(request.getName());
        survey.setPeriodStart(request.getPeriodStart());
        survey.setPeriodEnd(request.getPeriodEnd());
        survey.setDescription(request.getDescription());

        return mapToDto(surveyRepository.save(survey));
    }

    @Transactional
    public void deleteSurvey(Long id) {
        if (!surveyRepository.existsById(id)) {
            throw new ResourceNotFoundException("Survey not found with id: " + id);
        }
        surveyRepository.deleteById(id);
    }

    private SurveyDto mapToDto(Survey survey) {
        return new SurveyDto(
                survey.getId(),
                survey.getCode(),
                survey.getName(),
                survey.getPeriodStart(),
                survey.getPeriodEnd(),
                survey.getDescription(),
                survey.getCreatedBy().getId(),
                survey.getCreatedBy().getName(),
                survey.getCreatedAt()
        );
    }
}