package com.kptl.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.kptl.response.dto.ApiResponseDto;
import com.kptl.service.SectionService;
import com.kptl.service.TowerService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import static com.kptl.constant.ApiConstant.SECTION;
import static com.kptl.constant.ApiConstant.VIEW;
import static com.kptl.constant.ApiConstant.DROPDOWN;

@RestController
@RequestMapping(SECTION)
@RequiredArgsConstructor
@Slf4j
public class SectionController {

    private final TowerService towerService;
    
    private final SectionService sectionService;

    @GetMapping(VIEW)
    public ResponseEntity<ApiResponseDto> getSectionView(
            HttpServletRequest request,
            @RequestParam Long sectionId) {
        log.info("SectionViewController: getSectionView api called for sectionId={}", sectionId);
        return towerService.getSectionView(request, sectionId);
    }
    
    @GetMapping(DROPDOWN)
    public ResponseEntity<ApiResponseDto> getSectionDropdown(HttpServletRequest request,@RequestParam  Long projectId){
		return sectionService.getSectionDropdown(request,projectId);
    	
    }
}
