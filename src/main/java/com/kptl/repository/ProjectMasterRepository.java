package com.kptl.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Pageable;
import com.kptl.entity.ProjectMaster;

public interface ProjectMasterRepository  extends JpaRepository<ProjectMaster, Long>{

	boolean existsByProjectCodeIgnoreCaseAndDeletedDateIsNull(String projectCode);
	
	Page<ProjectMaster> findByDeletedDateIsNull(Pageable pageable);
}
