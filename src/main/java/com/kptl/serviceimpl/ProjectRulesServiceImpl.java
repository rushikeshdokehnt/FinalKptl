package com.kptl.serviceimpl;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.kptl.entity.ProjectMaster;
import com.kptl.entity.ProjectRules;
import com.kptl.repository.ProjectMasterRepository;
import com.kptl.repository.ProjectRulesRepository;
import com.kptl.request.dto.ProjectRulesRequestDto;
import com.kptl.response.dto.ApiResponseDto;
import com.kptl.response.dto.ProjectRulesResponseDto;
import com.kptl.service.ProjectRulesService;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProjectRulesServiceImpl implements ProjectRulesService {

    private final ProjectMasterRepository projectMasterRepository;
    private final ProjectRulesRepository projectRulesRepository;

    @Override
    public ResponseEntity<ApiResponseDto> getProjectRules(HttpServletRequest request, Long projectId) {
        log.info("ProjectRulesServiceImpl: fetching rules for projectId={}", projectId);

        ProjectMaster project = projectMasterRepository.findById(projectId)
                .filter(p -> p.getDeletedDate() == null)
                .orElseThrow(() -> new IllegalArgumentException("Project not found with id: " + projectId));

        ProjectRules rules = projectRulesRepository.findByProjectMaster_ProjectIdAndDeletedDateIsNull(projectId)
                .orElseGet(() -> ProjectRules.builder().projectMaster(project).build());

        return ResponseEntity.ok(ApiResponseDto.builder()
                .success(true)
                .message("Project rules fetched successfully")
                .data(mapToDto(rules, project))
                .build());
    }

    @Override
    @Transactional
    public ResponseEntity<ApiResponseDto> saveOrUpdateProjectRules(
            HttpServletRequest request,
            Long projectId,
            ProjectRulesRequestDto dto) {
        log.info("ProjectRulesServiceImpl: saving rules for projectId={}", projectId);

        ProjectMaster project = projectMasterRepository.findById(projectId)
                .filter(p -> p.getDeletedDate() == null)
                .orElseThrow(() -> new IllegalArgumentException("Project not found with id: " + projectId));

        ProjectRules rules = projectRulesRepository.findByProjectMaster_ProjectIdAndDeletedDateIsNull(projectId)
                .orElseGet(() -> ProjectRules.builder().projectMaster(project).build());

        if (dto.getRequireSurveyDone() != null) rules.setRequireSurveyDone(dto.getRequireSurveyDone());
        if (dto.getRequireRowClearance() != null) rules.setRequireRowClearance(dto.getRequireRowClearance());
        if (dto.getRequireAccessClear() != null) rules.setRequireAccessClear(dto.getRequireAccessClear());
        if (dto.getRequireMaterialAvailable() != null) rules.setRequireMaterialAvailable(dto.getRequireMaterialAvailable());
        if (dto.getRequireFoundationBeforeErection() != null) rules.setRequireFoundationBeforeErection(dto.getRequireFoundationBeforeErection());
        if (dto.getRequireSectionErectionForStringing() != null) rules.setRequireSectionErectionForStringing(dto.getRequireSectionErectionForStringing());

        if (dto.getCriticalPathWeight() != null) rules.setCriticalPathWeight(dto.getCriticalPathWeight());
        if (dto.getSectionReadinessWeight() != null) rules.setSectionReadinessWeight(dto.getSectionReadinessWeight());
        if (dto.getGangSkillWeight() != null) rules.setGangSkillWeight(dto.getGangSkillWeight());
        if (dto.getDistanceTravelWeight() != null) rules.setDistanceTravelWeight(dto.getDistanceTravelWeight());
        if (dto.getWeatherOpportunityWeight() != null) rules.setWeatherOpportunityWeight(dto.getWeatherOpportunityWeight());
        if (dto.getHistoricalProductivityWeight() != null) rules.setHistoricalProductivityWeight(dto.getHistoricalProductivityWeight());
        if (dto.getMobilizationCostWeight() != null) rules.setMobilizationCostWeight(dto.getMobilizationCostWeight());
        if (dto.getScheduleStabilityWeight() != null) rules.setScheduleStabilityWeight(dto.getScheduleStabilityWeight());

        ProjectRules saved = projectRulesRepository.save(rules);

        return ResponseEntity.ok(ApiResponseDto.builder()
                .success(true)
                .message("Project rules updated successfully")
                .data(mapToDto(saved, project))
                .build());
    }

    private ProjectRulesResponseDto mapToDto(ProjectRules rules, ProjectMaster project) {
        return ProjectRulesResponseDto.builder()
                .ruleId(rules.getRuleId())
                .projectId(project.getProjectId())
                .projectName(project.getProjectName())
                .requireSurveyDone(rules.getRequireSurveyDone())
                .requireRowClearance(rules.getRequireRowClearance())
                .requireAccessClear(rules.getRequireAccessClear())
                .requireMaterialAvailable(rules.getRequireMaterialAvailable())
                .requireFoundationBeforeErection(rules.getRequireFoundationBeforeErection())
                .requireSectionErectionForStringing(rules.getRequireSectionErectionForStringing())
                .criticalPathWeight(rules.getCriticalPathWeight())
                .sectionReadinessWeight(rules.getSectionReadinessWeight())
                .gangSkillWeight(rules.getGangSkillWeight())
                .distanceTravelWeight(rules.getDistanceTravelWeight())
                .weatherOpportunityWeight(rules.getWeatherOpportunityWeight())
                .historicalProductivityWeight(rules.getHistoricalProductivityWeight())
                .mobilizationCostWeight(rules.getMobilizationCostWeight())
                .scheduleStabilityWeight(rules.getScheduleStabilityWeight())
                .build();
    }
}
