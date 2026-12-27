package com.kptl.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.kptl.entity.TowerMaster;
import com.kptl.enums.WorkStatus;

@Repository
public interface TowerMasterRepository extends JpaRepository<TowerMaster, Long> {

    long countBySectionMaster_ProjectMaster_ProjectIdAndDeletedDateIsNull(Long projectId);

    long countBySectionMaster_ProjectMaster_ProjectIdAndWorkStatusAndDeletedDateIsNull(Long projectId, WorkStatus workStatus);

    long countBySectionMaster_SectionIdAndDeletedDateIsNull(Long sectionId);

    List<TowerMaster> findBySectionMaster_SectionIdAndDeletedDateIsNullOrderByTowerSequenceAsc(Long sectionId);

    List<TowerMaster> findBySectionMaster_ProjectMaster_ProjectIdAndDeletedDateIsNullOrderBySectionMaster_SectionIdAscTowerSequenceAsc(Long projectId);

    List<TowerMaster> findBySectionMaster_ProjectMaster_ProjectIdAndSectionMaster_SectionIdAndDeletedDateIsNullOrderByTowerSequenceAsc(
            Long projectId, Long sectionId);

    List<TowerMaster> findByDeletedDateIsNullOrderBySectionMaster_ProjectMaster_ProjectIdAscSectionMaster_SectionIdAscTowerSequenceAsc();

    Page<TowerMaster> findBySectionMaster_SectionIdAndDeletedDateIsNull(Long sectionId, Pageable pageable);

    Page<TowerMaster> findBySectionMaster_ProjectMaster_ProjectIdAndDeletedDateIsNull(Long projectId, Pageable pageable);

    Page<TowerMaster> findByDeletedDateIsNull(Pageable pageable);
}
