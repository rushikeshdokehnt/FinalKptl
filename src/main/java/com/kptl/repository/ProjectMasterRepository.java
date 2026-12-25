package com.kptl.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.kptl.entity.ProjectMaster;

public interface ProjectMasterRepository  extends JpaRepository<ProjectMaster, Long>{

	boolean existsByProjectCodeIgnoreCaseAndDeletedDateIsNull(String projectCode);

}
