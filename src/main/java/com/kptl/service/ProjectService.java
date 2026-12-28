package com.kptl.service;

import org.springframework.http.ResponseEntity;

import com.kptl.request.dto.CreateProjectRequestDto;
import com.kptl.response.dto.ApiResponseDto;

import jakarta.servlet.http.HttpServletRequest;

public interface ProjectService {

	ResponseEntity<ApiResponseDto> createProject(HttpServletRequest request,
			CreateProjectRequestDto createProjectRequestDto);

	ResponseEntity<ApiResponseDto> getProjects(HttpServletRequest request, Long projectId,int page,int size);

	ResponseEntity<ApiResponseDto> getProjectHealth(HttpServletRequest request);

	ResponseEntity<ApiResponseDto> getProjectOverview(HttpServletRequest request, Long projectId, int page, int size);

	ResponseEntity<ApiResponseDto> getProjectDropdown(HttpServletRequest request);

}
