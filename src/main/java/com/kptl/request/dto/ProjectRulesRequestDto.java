package com.kptl.request.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ProjectRulesRequestDto {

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
