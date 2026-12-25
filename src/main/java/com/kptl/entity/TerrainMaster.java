package com.kptl.entity;


import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "terrain_master")
@Getter
@Setter
public class TerrainMaster extends Auditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long terrainId;

    @Column(nullable = false, unique = true, length = 100)
    private String terrainType;
}
