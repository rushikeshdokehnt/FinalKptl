package com.kptl.controller;



import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.kptl.request.dto.CreateProjectRequestDto;
import com.kptl.request.dto.RoleUsecasesRequestDto;
import com.kptl.response.dto.ApiResponseDto;
import com.kptl.service.ProjectService;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import static com.kptl.constant.ApiConstant.ADD_ROLE_USECASES;
import static com.kptl.constant.ApiConstant.PROJECT;
import static com.kptl.constant.ApiConstant.ADD;

@RestController
@RequestMapping(PROJECT)
@RequiredArgsConstructor
@Slf4j
public class ProjectController {
	
	private final ProjectService projectService;

	@PostMapping(ADD)
	public ResponseEntity<ApiResponseDto> createProject(HttpServletRequest request,@RequestBody CreateProjectRequestDto createProjectRequestDto){
		log.info("ProjectController: createProject api called "+createProjectRequestDto.getProjectName());
		return projectService.createProject(request,createProjectRequestDto);
	}
	
	@GetMapping
	public ResponseEntity<ApiResponseDto> getProjects(HttpServletRequest request,@RequestParam(required = false) Long projectId){
		log.info("ProjectController: getProjects api called "+projectId);
		return projectService.getProjects(request,projectId);
	}
	
}
