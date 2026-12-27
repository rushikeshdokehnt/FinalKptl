package com.kptl.entity;

import java.time.Instant;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import com.kptl.enums.WorkStatus;
import com.kptl.enums.StringingMethod;

@Entity
@Table(name = "section_master")
@Getter
@Setter
public class SectionMaster extends Auditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long sectionId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "project_id", nullable = false)
    private ProjectMaster projectMaster;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "state_id", nullable = false)
    private StateMaster stateMaster;

    @Column(nullable = false, length = 50)
    private String fromAp;

    @Column(nullable = false, length = 50)
    private String toAp;

    @Column(nullable = false)
    private Integer span;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private StringingMethod stringingMethod;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private WorkStatus workStatus = WorkStatus.PENDING;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private WorkStatus stringingStatus = WorkStatus.PENDING;

    private Instant startDate;

    private Instant endDate;
}
