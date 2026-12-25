package com.kptl.entity;


import java.math.BigDecimal;

import com.kptl.enums.WorkStatus;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(
    name = "tower_master",
    uniqueConstraints = {
        @UniqueConstraint(
            columnNames = {"section_id", "tower_name"}
        ),
        @UniqueConstraint(
            columnNames = {"section_id", "tower_sequence"}
        )
    }
)
@Getter
@Setter
public class TowerMaster extends Auditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long towerId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "section_id", nullable = false)
    private SectionMaster sectionMaster;

    @Column(nullable = false, length = 100)
    private String towerName;

    @Column(nullable = false)
    private Integer towerSequence;

    @Column(length = 50)
    private String towerType;

    @Column(length = 50)
    private String towerCategory;

    @Column(precision = 8, scale = 3)
    private BigDecimal towerExtension;

    @Column(precision = 10, scale = 7)
    private BigDecimal longitude;

    @Column(precision = 10, scale = 7)
    private BigDecimal latitude;

    @Column(nullable = false)
    private Boolean isStartAp = false;

    @Column(nullable = false)
    private Boolean isEndAp = false;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private WorkStatus workStatus = WorkStatus.PENDING;
}
