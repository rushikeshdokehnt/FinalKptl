package com.kptl.response.dto;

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
public class TowerReadinessResponseDto {

    private Long towerId;
    private Long sectionId;
    private String sectionName;
    private Long projectId;
    private String projectName;
    private String towerName;
    private Integer sequenceNumber;
    private Boolean isCritical;
    private String surveyStatus;
    private String foundationStatus;
    private String erectionStatus;
    private String stringingStatus;
    private Boolean ready;
    private String blockedReason;
}
