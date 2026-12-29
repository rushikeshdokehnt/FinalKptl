package com.kptl.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.kptl.entity.GangMaster;

public interface GangMasterRepository extends JpaRepository<GangMaster, Long>{

	boolean existsByGangCode(String gangCode);

	Page<GangMaster> findByDeletedDateIsNull(Pageable pageable);

	Page<GangMaster> findByVendorMasterVendorIdAndDeletedDateIsNull(Long vendorId, Pageable pageable);


}
