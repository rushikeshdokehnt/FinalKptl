package com.kptl.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.kptl.entity.SectionMaster;

@Repository
public interface SectionMasterRepository extends JpaRepository<SectionMaster, Long> {
}
