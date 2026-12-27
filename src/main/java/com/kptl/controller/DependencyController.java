package com.kptl.controller;

import static com.kptl.constant.ApiConstant.BASE;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.kptl.response.dto.ApiResponseDto;
import com.kptl.service.DependencyService;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping(BASE + "/dependancy")
@RequiredArgsConstructor
@Slf4j
public class DependencyController {

    private final DependencyService dependencyService;

    @GetMapping
    public ResponseEntity<ApiResponseDto> getDependencies(
            HttpServletRequest request,
            @RequestParam Long projectId,
            @RequestParam(required = false) Long sectionId,
            @RequestParam(defaultValue = "towerwise") String filter,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        log.info("DependencyController: getDependencies api called for projectId={}, sectionId={}, filter={}, page={}, size={}",
                projectId, sectionId, filter, page, size);
        return dependencyService.getDependencies(request, projectId, sectionId, filter, page, size);
    }
}
