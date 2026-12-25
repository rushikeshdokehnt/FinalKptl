package com.kptl.entity;

import java.math.BigDecimal;
import java.time.Instant;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "project_master")
@Setter
@Getter
@RequiredArgsConstructor
public class ProjectMaster extends Auditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long projectId;

    private String sapProjectId;

    @Column(nullable = false)
    private String projectName;

    @Column(nullable = false, unique = true)
    private String projectCode;

    private String clientName;


    private Integer voltageLevel;

    @Column(precision = 10, scale = 3)
    private BigDecimal lengthInKm;

    
    

    private Instant plannedStartDate;

    private Instant plannedEndDate;

    private Instant actualStartDate;

    private Instant actualEndDate;

    private String projectStatus;
}