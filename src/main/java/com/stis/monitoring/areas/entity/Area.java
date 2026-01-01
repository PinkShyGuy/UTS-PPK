package com.stis.monitoring.areas.entity;

import com.stis.monitoring.common.enums.AreaLevel;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "area")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Area {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String code;

    @Column(nullable = false, length = 150)
    private String name;

    @Column(name = "parent_code", length = 50)
    private String parentCode;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AreaLevel level;
}