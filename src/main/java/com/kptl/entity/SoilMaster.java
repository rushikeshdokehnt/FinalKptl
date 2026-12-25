package com.kptl.entity;


import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "soil_master")
@Getter
@Setter
public class SoilMaster extends Auditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long soilId;

    @Column(nullable = false, unique = true, length = 100)
    private String soilType;
}
