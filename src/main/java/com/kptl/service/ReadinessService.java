package com.kptl.service;

import org.springframework.http.ResponseEntity;

import com.kptl.response.dto.ApiResponseDto;

import jakarta.servlet.http.HttpServletRequest;

public interface ReadinessService {

    ResponseEntity<ApiResponseDto> getReadiness(
            HttpServletRequest request,
            Long projectId,
            Long sectionId,
            String towerRedinessFilters,
            Long activityId,
            String searchTowerName,
            int page,
            int size);
}
