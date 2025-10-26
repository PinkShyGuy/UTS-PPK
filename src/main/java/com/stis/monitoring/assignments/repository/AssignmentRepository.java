package com.stis.monitoring.assignments.repository;

import com.stis.monitoring.assignments.entity.Assignment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AssignmentRepository extends JpaRepository<Assignment, Long> {
    boolean existsBySampleUnitId(Long sampleUnitId);

    @Query("SELECT a FROM Assignment a WHERE " +
            "(:surveyId IS NULL OR a.survey.id = :surveyId) AND " +
            "(:enumeratorId IS NULL OR a.enumerator.id = :enumeratorId) AND " +
            "(:areaId IS NULL OR a.sampleUnit.area.id = :areaId)")
    Page<Assignment> findByFilters(@Param("surveyId") Long surveyId,
                                   @Param("enumeratorId") Long enumeratorId,
                                   @Param("areaId") Long areaId,
                                   Pageable pageable);

    List<Assignment> findBySurveyId(Long surveyId);

    List<Assignment> findByEnumeratorId(Long enumeratorId);
}