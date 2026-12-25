package com.kptl.response.dto;

import java.math.BigDecimal;
import java.time.Instant;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProjectSummaryResponseDto {

    private Long projectId;
    private String projectName;
    private String projectCode;
    private String state;
    private Long totalTowers;
    private Long completedTowers;
    private BigDecimal lengthInKm;
    private Double towerWork;
    private Instant targetCompletionDate;
    private String status;
}
