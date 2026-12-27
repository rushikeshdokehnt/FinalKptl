package com.kptl.response.dto;

import java.util.UUID;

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
public class ProjectRulesResponseDto {

    private UUID ruleId;
    private Long projectId;
    private String projectName;
    private Boolean requireSurveyDone;
    private Boolean requireRowClearance;
    private Boolean requireAccessClear;
    private Boolean requireMaterialAvailable;
    private Boolean requireFoundationBeforeErection;
    private Boolean requireSectionErectionForStringing;
    private Double criticalPathWeight;
    private Double sectionReadinessWeight;
    private Double gangSkillWeight;
    private Double distanceTravelWeight;
    private Double weatherOpportunityWeight;
    private Double historicalProductivityWeight;
    private Double mobilizationCostWeight;
    private Double scheduleStabilityWeight;
}
