package com.kptl.entity;


import java.time.Duration;
import java.time.Instant;

import com.kptl.enums.BlockageStatus;
import com.kptl.enums.BlockageType;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(
    name = "tower_blockage"
)
@Getter
@Setter
public class TowerBlockage extends Auditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long towerBlockageId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
        name = "tower_activity_id",
        nullable = false
    )
    private TowerActivity towerActivity;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private BlockageType blockageType;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String blockageReason;

    @Column(nullable = false)
    private Instant blockageStartDate;

    private Instant expectedResolutionDate;

    private Instant blockageEndDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private BlockageStatus blockageStatus =
            BlockageStatus.OPEN;

    @Column(columnDefinition = "TEXT")
    private String resolutionRemark;

   
}
