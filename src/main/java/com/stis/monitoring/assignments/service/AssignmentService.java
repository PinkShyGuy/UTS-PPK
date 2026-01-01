package com.stis.monitoring.assignments.service;

import com.stis.monitoring.assignments.dto.AssignmentDto;
import com.stis.monitoring.assignments.dto.CreateAssignmentRequest;
import com.stis.monitoring.assignments.entity.Assignment;
import com.stis.monitoring.assignments.repository.AssignmentRepository;
import com.stis.monitoring.common.dto.PageResponse;
import com.stis.monitoring.common.enums.Role;
import com.stis.monitoring.common.enums.AssignmentStatus;
import com.stis.monitoring.common.enums.VisitStatus;
import com.stis.monitoring.common.exception.ResourceNotFoundException;
import com.stis.monitoring.common.exception.UnauthorizedException;
import com.stis.monitoring.samples.entity.SampleUnit;
import com.stis.monitoring.samples.repository.SampleRepository;
import com.stis.monitoring.surveys.entity.Survey;
import com.stis.monitoring.surveys.repository.SurveyRepository;
import com.stis.monitoring.users.entity.User;
import com.stis.monitoring.users.repository.UserRepository;
import com.stis.monitoring.visits.entity.VisitAttempt;
import com.stis.monitoring.visits.repository.VisitRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AssignmentService {

    private final AssignmentRepository assignmentRepository;
    private final SurveyRepository surveyRepository;
    private final SampleRepository sampleRepository;
    private final UserRepository userRepository;
    private final VisitRepository visitRepository;

    public PageResponse<AssignmentDto> getAllAssignments(Long surveyId, String enumeratorFilter, Long areaId,
                                                         int page, int size, String sortBy, String sortDir) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User currentUser = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Long enumeratorId = null;

        // Handle enumerator filter
        if ("me".equalsIgnoreCase(enumeratorFilter)) {
            enumeratorId = currentUser.getId();
        } else if (enumeratorFilter != null && currentUser.getRole() == Role.ENUMERATOR) {
            // ENUMERATOR can only see their own assignments
            enumeratorId = currentUser.getId();
        } else if (enumeratorFilter != null) {
            try {
                enumeratorId = Long.parseLong(enumeratorFilter);
            } catch (NumberFormatException e) {
                // Invalid format, ignore
            }
        } else if (currentUser.getRole() == Role.ENUMERATOR) {
            // ENUMERATOR without filter sees only their own
            enumeratorId = currentUser.getId();
        }

        Sort sort = sortDir.equalsIgnoreCase("desc") ? Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);

        Page<Assignment> assignmentPage = assignmentRepository.findByFilters(surveyId, enumeratorId, areaId, pageable);

        return new PageResponse<>(
                assignmentPage.getContent().stream().map(this::mapToDto).toList(),
                assignmentPage.getNumber(),
                assignmentPage.getSize(),
                assignmentPage.getTotalElements(),
                assignmentPage.getTotalPages(),
                assignmentPage.isLast()
        );
    }

    public AssignmentDto getAssignmentById(Long id) {
        Assignment assignment = assignmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Assignment not found with id: " + id));

        checkOwnershipOrSupervisor(assignment);

        return mapToDto(assignment);
    }

    @Transactional
    public AssignmentDto createAssignment(CreateAssignmentRequest request) {
        Survey survey = surveyRepository.findById(request.getSurveyId())
                .orElseThrow(() -> new ResourceNotFoundException("Survey not found with id: " + request.getSurveyId()));

        SampleUnit sampleUnit = sampleRepository.findById(request.getSampleUnitId())
                .orElseThrow(() -> new ResourceNotFoundException("Sample unit not found with id: " + request.getSampleUnitId()));

        User enumerator = userRepository.findById(request.getEnumeratorId())
                .orElseThrow(() -> new ResourceNotFoundException("Enumerator not found with id: " + request.getEnumeratorId()));

        if (enumerator.getRole() != Role.ENUMERATOR) {
            throw new IllegalArgumentException("User must have ENUMERATOR role");
        }

        // Check if sample is already assigned
        if (assignmentRepository.existsBySampleUnitId(request.getSampleUnitId())) {
            throw new IllegalArgumentException("Sample unit is already assigned");
        }

        if (request.getDueDate() != null && request.getDueDate().isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Due date must be in the future");
        }

        Assignment assignment = new Assignment();
        assignment.setSurvey(survey);
        assignment.setSampleUnit(sampleUnit);
        assignment.setEnumerator(enumerator);
        assignment.setDueDate(request.getDueDate());
        assignment.setPriority(request.getPriority());

        return mapToDto(assignmentRepository.save(assignment));
    }

    @Transactional
    public AssignmentDto updateAssignment(Long id, CreateAssignmentRequest request) {
        Assignment assignment = assignmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Assignment not found with id: " + id));

        if (request.getEnumeratorId() != null) {
            User enumerator = userRepository.findById(request.getEnumeratorId())
                    .orElseThrow(() -> new ResourceNotFoundException("Enumerator not found with id: " + request.getEnumeratorId()));

            if (enumerator.getRole() != Role.ENUMERATOR) {
                throw new IllegalArgumentException("User must have ENUMERATOR role");
            }

            assignment.setEnumerator(enumerator);
        }

        if (request.getDueDate() != null) {
            assignment.setDueDate(request.getDueDate());
        }

        if (request.getPriority() != null) {
            assignment.setPriority(request.getPriority());
        }

        return mapToDto(assignmentRepository.save(assignment));
    }

    @Transactional
    public void deleteAssignment(Long id) {
        if (!assignmentRepository.existsById(id)) {
            throw new ResourceNotFoundException("Assignment not found with id: " + id);
        }
        assignmentRepository.deleteById(id);
    }

    private void checkOwnershipOrSupervisor(Assignment assignment) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User currentUser = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (currentUser.getRole() == Role.ENUMERATOR &&
                !assignment.getEnumerator().getId().equals(currentUser.getId())) {
            throw new UnauthorizedException("You can only access your own assignments");
        }
    }

    private AssignmentDto mapToDto(Assignment assignment) {
        List<VisitAttempt> visits = visitRepository.findByAssignmentIdOrderByVisitNoAsc(assignment.getId());

        // Use the entity status field directly
        String status = assignment.getStatus().name();
        String lastVisitStatus = null;

        if (!visits.isEmpty()) {
            VisitAttempt lastVisit = visits.stream()
                    .max(Comparator.comparing(VisitAttempt::getVisitNo))
                    .orElse(null);

            if (lastVisit != null) {
                lastVisitStatus = lastVisit.getStatus().name();
            }
        }

        return new AssignmentDto(
                assignment.getId(),
                assignment.getSurvey().getId(),
                assignment.getSurvey().getCode(),
                assignment.getSampleUnit().getId(),
                assignment.getSampleUnit().getSampleCode(),
                assignment.getSampleUnit().getTargetName(),
                assignment.getSampleUnit().getAddress(),
                assignment.getEnumerator().getId(),
                assignment.getEnumerator().getName(),
                assignment.getAssignedAt(),
                assignment.getDueDate(),
                assignment.getPriority(),
                status,
                visits.size(),
                lastVisitStatus
        );
    }

    @Transactional
    public AssignmentDto updateAssignmentStatus(Long id, String status) {
        var assignment = assignmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Assignment not found with id: " + id));

        assignment.setStatus(AssignmentStatus.valueOf(status));
        assignment = assignmentRepository.save(assignment);

        return mapToDto(assignment);
    }
}
