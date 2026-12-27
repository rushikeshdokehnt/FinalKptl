package com.kptl.service;

import org.springframework.http.ResponseEntity;

import com.kptl.request.dto.AddTowersWithSectionsRequestDto;
import com.kptl.response.dto.ApiResponseDto;

import jakarta.servlet.http.HttpServletRequest;

public interface TowerService {

    ResponseEntity<ApiResponseDto> addTowersWithSections(HttpServletRequest request, AddTowersWithSectionsRequestDto dto);

    ResponseEntity<ApiResponseDto> getSectionView(HttpServletRequest request, Long sectionId);
}
