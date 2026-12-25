package com.kptl.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.kptl.entity.TerrainMaster;

@Repository
public interface TerrainMasterRepository extends JpaRepository<TerrainMaster, Long> {
}
