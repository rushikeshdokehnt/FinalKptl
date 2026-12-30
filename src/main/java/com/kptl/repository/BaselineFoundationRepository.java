package com.kptl.repository;


import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.kptl.entity.BaselineFoundation;

@Repository
public interface BaselineFoundationRepository extends JpaRepository<BaselineFoundation, Long> {
}
