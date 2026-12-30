package com.kptl.serviceimpl;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.kptl.repository.ActivityMasterRepository;
import com.kptl.response.dto.ActivityDropdownDto;
import com.kptl.response.dto.ApiResponseDto;
import com.kptl.service.ActivityService;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class ActivityServiceImpl implements ActivityService {

    private final ActivityMasterRepository activityMasterRepository;

    @Override
    public ResponseEntity<ApiResponseDto> getActivityDropdown(HttpServletRequest request) {
        log.info("ActivityServiceImpl: fetching activity dropdown");

        List<ActivityDropdownDto> dropdown = activityMasterRepository
                .findByDeletedDateIsNullOrderByActivityIdAsc()
                .stream()
                .map(a -> ActivityDropdownDto.builder()
                        .activityId(a.getActivityId())
                        .activityName(a.getActivityType())
                        .build())
                .toList();

        return ResponseEntity.ok(ApiResponseDto.builder()
                .success(true)
                .message("Activity dropdown fetched successfully")
                .data(dropdown)
                .build());
    }
}
