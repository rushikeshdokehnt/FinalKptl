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
	public ResponseEntity<ApiResponseDto> getProjects(
	        HttpServletRequest request,
	        @RequestParam(required = false) Long projectId,
	        @RequestParam(defaultValue = "0") int page,
	        @RequestParam(defaultValue = "10") int size) {

	    log.info("ProjectController: getProjects called, projectId: {}, page: {}, size: {}",
	            projectId, page, size);

	    return projectService.getProjects(request, projectId, page, size);
	}

	@GetMapping("/health")
	public ResponseEntity<ApiResponseDto> getProjectHealth(HttpServletRequest request){
		log.info("ProjectController: getProjectHealth api called");
		return projectService.getProjectHealth(request);
	}

	@GetMapping("/overview")
	public ResponseEntity<ApiResponseDto> getProjectOverview(
			HttpServletRequest request,
			@RequestParam Long projectId,
			@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "10") int size){
		log.info("ProjectController: getProjectOverview api called for projectId={}, page={}, size={}", projectId, page, size);
		return projectService.getProjectOverview(request, projectId, page, size);
	}
	
}
