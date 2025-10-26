package com.stis.monitoring.visits.service;

import com.stis.monitoring.assignments.entity.Assignment;
import com.stis.monitoring.assignments.repository.AssignmentRepository;
import com.stis.monitoring.attachments.repository.AttachmentRepository;
import com.stis.monitoring.common.enums.Role;
import com.stis.monitoring.common.exception.ResourceNotFoundException;
import com.stis.monitoring.common.exception.UnauthorizedException;
import com.stis.monitoring.users.entity.User;
import com.stis.monitoring.users.repository.UserRepository;
import com.stis.monitoring.visits.dto.CreateVisitRequest;
import com.stis.monitoring.visits.dto.VisitDto;
import com.stis.monitoring.visits.entity.VisitAttempt;
import com.stis.monitoring.visits.repository.VisitRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
@RequiredArgsConstructor
public class VisitService {

    private final VisitRepository visitRepository;
    private final AssignmentRepository assignmentRepository;
    private final UserRepository userRepository;
    private final AttachmentRepository attachmentRepository;

    public List<VisitDto> getVisitsByAssignment(Long assignmentId) {
        Assignment assignment = assignmentRepository.findById(assignmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Assignment not found with id: " + assignmentId));

        checkOwnershipOrSupervisor(assignment);

        List<VisitAttempt> visits = visitRepository.findByAssignmentIdOrderByVisitNoAsc(assignmentId);
        return visits.stream().map(this::mapToDto).toList();
    }

    public VisitDto getVisitById(Long id) {
        VisitAttempt visit = visitRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Visit not found with id: " + id));

        checkOwnershipOrSupervisor(visit.getAssignment());

        return mapToDto(visit);
    }

    @Transactional
    public VisitDto createVisit(Long assignmentId, CreateVisitRequest request) {
        Assignment assignment = assignmentRepository.findById(assignmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Assignment not found with id: " + assignmentId));

        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User currentUser = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        // ENUMERATOR can only create visits for their own assignments
        if (currentUser.getRole() == Role.ENUMERATOR &&
                !assignment.getEnumerator().getId().equals(currentUser.getId())) {
            throw new UnauthorizedException("You can only create visits for your own assignments");
        }

        // Check if visit number already exists
        if (visitRepository.findByAssignmentIdAndVisitNo(assignmentId, request.getVisitNo()).isPresent()) {
            throw new IllegalArgumentException("Visit number " + request.getVisitNo() + " already exists for this assignment");
        }

        // Validate visit time (allow small time skew)
        Instant now = Instant.now();
        Instant maxAllowed = now.plus(5, ChronoUnit.MINUTES);

        if (request.getVisitTime().isAfter(maxAllowed)) {
            throw new IllegalArgumentException("Visit time cannot be in the future");
        }

        VisitAttempt visit = new VisitAttempt();
        visit.setAssignment(assignment);
        visit.setVisitNo(request.getVisitNo());
        visit.setVisitTime(request.getVisitTime());
        visit.setStatus(request.getStatus());
        visit.setNotes(request.getNotes());
        visit.setLatitude(request.getLatitude());
        visit.setLongitude(request.getLongitude());
        visit.setCreatedBy(currentUser);

        return mapToDto(visitRepository.save(visit));
    }

    private void checkOwnershipOrSupervisor(Assignment assignment) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User currentUser = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (currentUser.getRole() == Role.ENUMERATOR &&
                !assignment.getEnumerator().getId().equals(currentUser.getId())) {
            throw new UnauthorizedException("You can only access visits for your own assignments");
        }
    }

    private VisitDto mapToDto(VisitAttempt visit) {
        int attachmentCount = attachmentRepository.countByVisitAttemptId(visit.getId());

        return new VisitDto(
                visit.getId(),
                visit.getAssignment().getId(),
                visit.getVisitNo(),
                visit.getVisitTime(),
                visit.getStatus(),
                visit.getNotes(),
                visit.getLatitude(),
                visit.getLongitude(),
                visit.getCreatedBy().getId(),
                visit.getCreatedBy().getName(),
                visit.getCreatedAt(),
                attachmentCount
        );
    }
}