package com.kptl.repository;

import java.util.List;
import java.util.Set;

import org.springframework.data.jpa.repository.JpaRepository;

import com.kptl.entity.StateMaster;

public interface StateMasterRepository extends JpaRepository<StateMaster, Long>{

	List<StateMaster> findAllByStateIdInAndDeletedDateIsNull(Set<Long> stateIds);

}
