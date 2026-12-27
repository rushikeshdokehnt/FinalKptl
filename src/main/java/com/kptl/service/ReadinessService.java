package com.kptl.service;

import org.springframework.http.ResponseEntity;

import com.kptl.response.dto.ApiResponseDto;

import jakarta.servlet.http.HttpServletRequest;

public interface ReadinessService {

    ResponseEntity<ApiResponseDto> getReadiness(
            HttpServletRequest request,
            Long projectId,
            Long sectionId,
            String stage,
            int page,
            int size);
}
