package com.kptl.entity;


import java.util.ArrayList;
import java.util.List;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import com.fasterxml.jackson.databind.JsonNode;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "tower_details")
@Getter
@Setter
public class TowerDetails extends Auditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long towerDetailsId;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
        name = "tower_id",
        nullable = false,
        unique = true
    )
    private TowerMaster towerMaster;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "soil_id")
    private SoilMaster soilMaster;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "terrain_id")
    private TerrainMaster terrainMaster;

    @Column(length = 50)
    private String coastalType;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private JsonNode requiredSkill;

    @Column(nullable = false)
    private Boolean isCritical = false;

    @Column(columnDefinition = "TEXT")
    private String criticalReason;
}
