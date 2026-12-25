package com.kptl.repository;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.springframework.data.jpa.repository.JpaRepository;
import com.kptl.entity.UserMaster;

public interface UserMasterRepository extends JpaRepository<UserMaster, Long>{

	Optional<UserMaster> findByEmail(String email);

	List<UserMaster> findAllByUserIdInAndDeletedDateIsNull(Set<Long> userIds);

}
