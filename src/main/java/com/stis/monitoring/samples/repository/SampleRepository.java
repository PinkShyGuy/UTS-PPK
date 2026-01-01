package com.stis.monitoring.samples.repository;

import com.stis.monitoring.samples.entity.SampleUnit;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface SampleRepository extends JpaRepository<SampleUnit, Long> {
    @Query("SELECT s FROM SampleUnit s WHERE s.survey.id = :surveyId AND s.sampleCode = :sampleCode")
    Optional<SampleUnit> findBySurveyIdAndSampleCode(@Param("surveyId") Long surveyId,
                                                     @Param("sampleCode") String sampleCode);

    @Query("SELECT s FROM SampleUnit s " +
            "LEFT JOIN Assignment a ON a.sampleUnit.id = s.id " +
            "WHERE s.survey.id = :surveyId AND " +
            "(:areaCode IS NULL OR s.area.code = :areaCode) AND " +
            "(:assigned IS NULL OR " +
            "  (:assigned = true AND a.id IS NOT NULL) OR " +
            "  (:assigned = false AND a.id IS NULL)) AND " +
            "(:q IS NULL OR " +
            "  LOWER(s.sampleCode) LIKE LOWER(CONCAT('%', :q, '%')) OR " +
            "  LOWER(s.targetName) LIKE LOWER(CONCAT('%', :q, '%')))")
    Page<SampleUnit> findBySurveyWithFilters(@Param("surveyId") Long surveyId,
                                             @Param("areaCode") String areaCode,
                                             @Param("assigned") Boolean assigned,
                                             @Param("q") String q,
                                             Pageable pageable);
}