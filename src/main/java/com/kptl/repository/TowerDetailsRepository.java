package com.kptl.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.kptl.entity.TowerDetails;

@Repository
public interface TowerDetailsRepository extends JpaRepository<TowerDetails, Long> {

    Optional<TowerDetails> findByTowerMaster_TowerIdAndDeletedDateIsNull(Long towerId);
}
