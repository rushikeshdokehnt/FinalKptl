package com.kptl.repository;


import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.kptl.entity.BaselineErection;

@Repository
public interface BaselineErectionRepository extends JpaRepository<BaselineErection, Long> {
}
