package com.kptl.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.kptl.entity.TowerMaster;
import com.kptl.enums.WorkStatus;

@Repository
public interface TowerMasterRepository extends JpaRepository<TowerMaster, Long> {

    long countBySectionMaster_ProjectMaster_ProjectIdAndDeletedDateIsNull(Long projectId);

    long countBySectionMaster_ProjectMaster_ProjectIdAndWorkStatusAndDeletedDateIsNull(Long projectId, WorkStatus workStatus);
}
