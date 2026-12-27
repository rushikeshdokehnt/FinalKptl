package com.kptl.controller;

import static com.kptl.constant.ApiConstant.MAP;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.kptl.response.dto.ApiResponseDto;
import com.kptl.service.MapService;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping(MAP)
@RequiredArgsConstructor
@Slf4j
public class MapController {

    private final MapService mapService;

    @GetMapping
    public ResponseEntity<ApiResponseDto> getMapTowers(
            HttpServletRequest request,
            @RequestParam(required = false) Long projectId,
            @RequestParam(required = false) Long sectionId) {
        log.info("MapController: getMapTowers api called for projectId={}, sectionId={}", projectId, sectionId);
        return mapService.getMapTowers(request, projectId, sectionId);
    }
}
