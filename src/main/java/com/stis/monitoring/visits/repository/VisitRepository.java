package com.stis.monitoring.visits.repository;

import com.stis.monitoring.visits.entity.VisitAttempt;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface VisitRepository extends JpaRepository<VisitAttempt, Long> {
    List<VisitAttempt> findByAssignmentIdOrderByVisitNoAsc(Long assignmentId);

    Optional<VisitAttempt> findByAssignmentIdAndVisitNo(Long assignmentId, Integer visitNo);
}