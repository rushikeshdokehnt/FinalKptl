package com.kptl.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.kptl.entity.ActivityMaster;

@Repository
public interface ActivityMasterRepository extends JpaRepository<ActivityMaster, Long> {

    List<ActivityMaster> findByDeletedDateIsNullOrderByActivityIdAsc();
}
