package com.kptl.service;

import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;

import com.kptl.request.dto.TowerStockRequestDto;
import com.kptl.response.dto.ApiResponseDto;

import jakarta.servlet.http.HttpServletRequest;

public interface TowerStockService {

    ResponseEntity<ApiResponseDto> getTowerStocks(
            Long projectId, String towerType, String plant, String search, int page, int size);

    ResponseEntity<ApiResponseDto> getLookups();

    ResponseEntity<ApiResponseDto> createTowerStock(HttpServletRequest request, TowerStockRequestDto dto);

    ResponseEntity<ApiResponseDto> updateTowerStock(HttpServletRequest request, Long id, TowerStockRequestDto dto);

    ResponseEntity<ApiResponseDto> deleteTowerStock(HttpServletRequest request, Long id);

    ResponseEntity<byte[]> downloadTemplate();

    ResponseEntity<ApiResponseDto> bulkImport(HttpServletRequest request, Long projectId, MultipartFile file);
}
