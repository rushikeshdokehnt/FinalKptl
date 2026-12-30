package com.kptl.service;

import org.springframework.http.ResponseEntity;

import com.kptl.response.dto.ApiResponseDto;

import jakarta.servlet.http.HttpServletRequest;

public interface ActivityService {

    ResponseEntity<ApiResponseDto> getActivityDropdown(HttpServletRequest request);
}
