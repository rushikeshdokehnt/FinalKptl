package com.kptl.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.kptl.entity.TowerBlockage;
import com.kptl.enums.BlockageStatus;

@Repository
public interface TowerBlockageRepository extends JpaRepository<TowerBlockage, Long> {

    boolean existsByTowerActivity_TowerMaster_SectionMaster_ProjectMaster_ProjectIdAndDeletedDateIsNullAndBlockageStatusNot(
            Long projectId,
            BlockageStatus blockageStatus);
}
