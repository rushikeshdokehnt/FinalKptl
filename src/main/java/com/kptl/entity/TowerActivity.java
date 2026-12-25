package com.kptl.entity;


import java.time.Instant;

import com.kptl.enums.TowerActivityStatus;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(
    name = "tower_activity",
    uniqueConstraints = {
        @UniqueConstraint(
            columnNames = {"tower_id", "activity_id"}
        )
    },
    indexes = {
        @Index(
            name = "idx_tower_activity_activity",
            columnList = "activity_id"
        ),
        @Index(
            name = "idx_tower_activity_status",
            columnList = "status"
        )
    }
)
@Getter
@Setter
public class TowerActivity extends Auditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long towerActivityId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tower_id", nullable = false)
    private TowerMaster towerMaster;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "activity_id", nullable = false)
    private ActivityMaster activityMaster;

    private Instant plannedStartDate;

    private Instant plannedEndDate;

    private Instant actualStartDate;

    private Instant actualEndDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private TowerActivityStatus status =
            TowerActivityStatus.PENDING;
}
