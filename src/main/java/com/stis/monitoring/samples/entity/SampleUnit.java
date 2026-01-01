package com.stis.monitoring.samples.entity;

import com.stis.monitoring.areas.entity.Area;
import com.stis.monitoring.surveys.entity.Survey;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "sample_unit")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SampleUnit {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "survey_id", nullable = false)
    private Survey survey;

    @Column(name = "sample_code", nullable = false, length = 100)
    private String sampleCode;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "area_code", referencedColumnName = "code", nullable = false)
    private Area area;

    @Column(length = 255)
    private String address;

    @Column(name = "target_name", length = 150)
    private String targetName;
}