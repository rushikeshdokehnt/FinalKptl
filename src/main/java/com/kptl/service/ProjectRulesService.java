package com.kptl.service;

import org.springframework.http.ResponseEntity;

import com.kptl.request.dto.ProjectRulesRequestDto;
import com.kptl.response.dto.ApiResponseDto;

import jakarta.servlet.http.HttpServletRequest;

public interface ProjectRulesService {

    ResponseEntity<ApiResponseDto> getProjectRules(HttpServletRequest request, Long projectId);

    ResponseEntity<ApiResponseDto> saveOrUpdateProjectRules(HttpServletRequest request, Long projectId, ProjectRulesRequestDto dto);
}
