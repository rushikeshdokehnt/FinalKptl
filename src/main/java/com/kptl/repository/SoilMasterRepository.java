package com.kptl.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.kptl.entity.SoilMaster;

@Repository
public interface SoilMasterRepository extends JpaRepository<SoilMaster, Long> {
}
