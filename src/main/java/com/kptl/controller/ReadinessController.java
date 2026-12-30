package com.kptl.controller;

import static com.kptl.constant.ApiConstant.TOWER_READINESS;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.kptl.response.dto.ApiResponseDto;
import com.kptl.service.ReadinessService;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping(TOWER_READINESS)
@RequiredArgsConstructor
@Slf4j
public class ReadinessController {

    private final ReadinessService readinessService;

    @GetMapping
    public ResponseEntity<ApiResponseDto> getReadiness(
            HttpServletRequest request,
            @RequestParam Long projectId,
            @RequestParam(required = false) Long sectionId,
            @RequestParam(required = false) String towerRedinessFilters,
            @RequestParam(required = false) Long activityId,
            @RequestParam(required = false) String searchTowerName,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        log.info("ReadinessController: getReadiness api called for projectId={}, sectionId={}, filter={}, activityId={}, search={}, page={}, size={}",
                projectId, sectionId, towerRedinessFilters, activityId, searchTowerName, page, size);
        return readinessService.getReadiness(
                request, projectId, sectionId, towerRedinessFilters, activityId, searchTowerName, page, size);
    }
}
