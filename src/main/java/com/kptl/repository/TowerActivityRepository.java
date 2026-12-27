package com.kptl.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.kptl.entity.TowerActivity;
import com.kptl.enums.TowerActivityStatus;

@Repository
public interface TowerActivityRepository extends JpaRepository<TowerActivity, Long> {

    @Query("""
            SELECT COUNT(ta)
            FROM TowerActivity ta
            WHERE ta.towerMaster.sectionMaster.sectionId = :sectionId
              AND ta.deletedDate IS NULL
              AND ta.status = :status
              AND LOWER(ta.activityMaster.activityType) LIKE LOWER(CONCAT('%', :activityKeyword, '%'))
            """)
    long countCompletedBySectionAndActivityKeyword(
            @Param("sectionId") Long sectionId,
            @Param("status") TowerActivityStatus status,
            @Param("activityKeyword") String activityKeyword);

    long countByTowerMaster_SectionMaster_SectionIdAndStatusAndDeletedDateIsNull(
            Long sectionId,
            TowerActivityStatus status);

    Optional<TowerActivity> findTopByTowerMaster_TowerIdAndDeletedDateIsNullOrderByUpdatedDateDescTowerActivityIdDesc(
            Long towerId);

    List<TowerActivity> findByTowerMaster_TowerIdAndDeletedDateIsNull(Long towerId);
}
