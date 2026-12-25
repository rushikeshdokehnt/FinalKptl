package com.kptl.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.kptl.entity.ProjectUser;

public interface ProjectUserRepository extends JpaRepository<ProjectUser, Long> {

}
