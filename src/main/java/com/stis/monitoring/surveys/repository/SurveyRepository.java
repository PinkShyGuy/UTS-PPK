package com.stis.monitoring.surveys.repository;

import com.stis.monitoring.surveys.entity.Survey;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.Optional;

@Repository
public interface SurveyRepository extends JpaRepository<Survey, Long> {
    Optional<Survey> findByCode(String code);
    boolean existsByCode(String code);

    @Query("SELECT s FROM Survey s WHERE " +
            "(:code IS NULL OR s.code = :code) AND " +
            "(:active IS NULL OR (:active = true AND CURRENT_DATE BETWEEN s.periodStart AND s.periodEnd) OR (:active = false AND (CURRENT_DATE < s.periodStart OR CURRENT_DATE > s.periodEnd))) AND " +
            "(:q IS NULL OR LOWER(s.name) LIKE LOWER(CONCAT('%', :q, '%')) OR LOWER(s.code) LIKE LOWER(CONCAT('%', :q, '%')))")
    Page<Survey> findByFilters(@Param("code") String code, @Param("active") Boolean active, @Param("q") String q, Pageable pageable);
}
