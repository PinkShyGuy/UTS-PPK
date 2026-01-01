package com.stis.monitoring.assignments.entity;

import com.stis.monitoring.common.enums.AssignmentStatus;
import com.stis.monitoring.common.enums.Priority;
import com.stis.monitoring.samples.entity.SampleUnit;
import com.stis.monitoring.surveys.entity.Survey;
import com.stis.monitoring.users.entity.User;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "assignment")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Assignment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "survey_id", nullable = false)
    private Survey survey;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sample_unit_id", nullable = false)
    private SampleUnit sampleUnit;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "enumerator_id", nullable = false)
    private User enumerator;

    @CreationTimestamp
    @Column(name = "assigned_at", nullable = false, updatable = false)
    private Instant assignedAt;

    @Column(name = "due_date")
    private LocalDate dueDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Priority priority = Priority.MEDIUM;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private AssignmentStatus status = AssignmentStatus.PENDING;
}
