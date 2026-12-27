package com.kptl.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.kptl.entity.TowerBlockage;
import com.kptl.enums.BlockageStatus;

@Repository
public interface TowerBlockageRepository extends JpaRepository<TowerBlockage, Long> {

    boolean existsByTowerActivity_TowerMaster_SectionMaster_ProjectMaster_ProjectIdAndDeletedDateIsNullAndBlockageStatusNot(
            Long projectId,
            BlockageStatus blockageStatus);

    @Query("""
            SELECT COUNT(DISTINCT tb.towerActivity.towerMaster.towerId)
            FROM TowerBlockage tb
            WHERE tb.towerActivity.towerMaster.sectionMaster.sectionId = :sectionId
              AND tb.deletedDate IS NULL
              AND tb.blockageStatus <> :resolvedStatus
            """)
    long countBlockedTowersBySectionId(
            @Param("sectionId") Long sectionId,
            @Param("resolvedStatus") BlockageStatus resolvedStatus);

    Optional<TowerBlockage> findFirstByTowerActivity_TowerMaster_TowerIdAndDeletedDateIsNullAndBlockageStatusNotOrderByBlockageStartDateDesc(
            Long towerId,
            BlockageStatus resolvedStatus);

    List<TowerBlockage> findByTowerActivity_TowerMaster_TowerIdAndDeletedDateIsNullAndBlockageStatusNot(
            Long towerId,
            BlockageStatus resolvedStatus);
}
