package com.kptl.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.kptl.entity.SectionMaster;
import com.kptl.enums.WorkStatus;

@Repository
public interface SectionMasterRepository extends JpaRepository<SectionMaster, Long> {

    List<SectionMaster> findByProjectMaster_ProjectIdAndDeletedDateIsNullOrderBySectionIdAsc(Long projectId);

    Page<SectionMaster> findByProjectMaster_ProjectIdAndDeletedDateIsNullOrderBySectionIdAsc(Long projectId, Pageable pageable);

    long countByProjectMaster_ProjectIdAndDeletedDateIsNull(Long projectId);

    long countByProjectMaster_ProjectIdAndStringingStatusAndDeletedDateIsNull(Long projectId, WorkStatus stringingStatus);
}
