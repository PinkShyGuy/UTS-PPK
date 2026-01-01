package com.stis.monitoring.areas.repository;

import com.stis.monitoring.areas.entity.Area;
import com.stis.monitoring.common.enums.AreaLevel;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AreaRepository extends JpaRepository<Area, Long> {
    Optional<Area> findByCode(String code);
    boolean existsByCode(String code);

    @Query("SELECT a FROM Area a WHERE " +
            "(:level IS NULL OR a.level = :level) AND " +
            "(:parentCode IS NULL OR a.parentCode = :parentCode) AND " +
            "(:q IS NULL OR LOWER(a.name) LIKE LOWER(CONCAT('%', :q, '%')) OR LOWER(a.code) LIKE LOWER(CONCAT('%', :q, '%')))")
    Page<Area> findByFilters(@Param("level") AreaLevel level, @Param("parentCode") String parentCode, @Param("q") String q, Pageable pageable);
}