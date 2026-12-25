package com.kptl.controller;

import static com.kptl.constant.ApiConstant.ADD;
import static com.kptl.constant.ApiConstant.TOWERS;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.kptl.request.dto.AddTowersWithSectionsRequestDto;
import com.kptl.response.dto.ApiResponseDto;
import com.kptl.service.TowerService;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping(TOWERS)
@RequiredArgsConstructor
@Slf4j
public class TowerController {

    private final TowerService towerService;

    @PostMapping(ADD)
    public ResponseEntity<ApiResponseDto> addTowersWithSections(
            HttpServletRequest request,
            @RequestBody AddTowersWithSectionsRequestDto dto) {
        log.info("TowerController: addTowersWithSections api called for projectId={}", dto.getProjectId());
        return towerService.addTowersWithSections(request, dto);
    }
}
