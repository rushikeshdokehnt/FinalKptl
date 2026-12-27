package com.kptl.controller;

import static com.kptl.constant.ApiConstant.BASE;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.kptl.request.dto.ProjectRulesRequestDto;
import com.kptl.response.dto.ApiResponseDto;
import com.kptl.service.ProjectRulesService;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping(BASE + "/project-rules")
@RequiredArgsConstructor
@Slf4j
public class ProjectRulesController {

    private final ProjectRulesService projectRulesService;

    @GetMapping
    public ResponseEntity<ApiResponseDto> getProjectRules(
            HttpServletRequest request,
            @RequestParam Long projectId) {
        log.info("ProjectRulesController: getProjectRules api called for projectId={}", projectId);
        return projectRulesService.getProjectRules(request, projectId);
    }

    @PutMapping
    public ResponseEntity<ApiResponseDto> saveOrUpdateProjectRules(
            HttpServletRequest request,
            @RequestParam Long projectId,
            @RequestBody ProjectRulesRequestDto dto) {
        log.info("ProjectRulesController: saveOrUpdateProjectRules api called for projectId={}", projectId);
        return projectRulesService.saveOrUpdateProjectRules(request, projectId, dto);
    }
}
