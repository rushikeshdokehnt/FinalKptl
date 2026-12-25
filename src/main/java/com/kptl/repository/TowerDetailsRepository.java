package com.kptl.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.kptl.entity.TowerDetails;

@Repository
public interface TowerDetailsRepository extends JpaRepository<TowerDetails, Long> {
}
