package com.kptl.controller;

import static com.kptl.constant.ApiConstant.BASE;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.kptl.response.dto.ApiResponseDto;
import com.kptl.service.ActivityService;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping(BASE + "/activity")
@RequiredArgsConstructor
@Slf4j
public class ActivityController {

    private final ActivityService activityService;

    @GetMapping("/dropdown")
    public ResponseEntity<ApiResponseDto> getActivityDropdown(HttpServletRequest request) {
        log.info("ActivityController: getActivityDropdown api called");
        return activityService.getActivityDropdown(request);
    }
}
