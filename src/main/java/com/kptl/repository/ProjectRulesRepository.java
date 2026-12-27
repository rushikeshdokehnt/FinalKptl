package com.kptl.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.kptl.entity.ProjectRules;

@Repository
public interface ProjectRulesRepository extends JpaRepository<ProjectRules, UUID> {

    Optional<ProjectRules> findByProjectMaster_ProjectIdAndDeletedDateIsNull(Long projectId);
}
