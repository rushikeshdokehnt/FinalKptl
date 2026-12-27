package com.kptl.service;

import org.springframework.http.ResponseEntity;

import com.kptl.response.dto.ApiResponseDto;

import jakarta.servlet.http.HttpServletRequest;

public interface DependencyService {

    ResponseEntity<ApiResponseDto> getDependencies(
            HttpServletRequest request,
            Long projectId,
            Long sectionId,
            String filter,
            int page,
            int size);
}
