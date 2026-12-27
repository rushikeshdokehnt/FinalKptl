package com.kptl.serviceimpl;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.kptl.entity.ActivityMaster;
import com.kptl.entity.ProjectRules;
import com.kptl.entity.SectionMaster;
import com.kptl.entity.TowerActivity;
import com.kptl.entity.TowerBlockage;
import com.kptl.entity.TowerMaster;
import com.kptl.enums.BlockageStatus;
import com.kptl.enums.TowerActivityStatus;
import com.kptl.repository.ActivityMasterRepository;
import com.kptl.repository.ProjectRulesRepository;
import com.kptl.repository.TowerActivityRepository;
import com.kptl.repository.TowerBlockageRepository;
import com.kptl.repository.TowerDetailsRepository;
import com.kptl.repository.TowerMasterRepository;
import com.kptl.response.dto.ApiResponseDto;
import com.kptl.response.dto.PagedResponseDto;
import com.kptl.response.dto.TowerReadinessResponseDto;
import com.kptl.service.ReadinessService;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class ReadinessServiceImpl implements ReadinessService {

    private final TowerMasterRepository towerMasterRepository;
    private final TowerDetailsRepository towerDetailsRepository;
    private final TowerActivityRepository towerActivityRepository;
    private final TowerBlockageRepository towerBlockageRepository;
    private final ProjectRulesRepository projectRulesRepository;
    private final ActivityMasterRepository activityMasterRepository;

    @Override
    public ResponseEntity<ApiResponseDto> getReadiness(
            HttpServletRequest request,
            Long projectId,
            Long sectionId,
            String stage,
            int page,
            int size) {

        log.info("ReadinessServiceImpl: fetching readiness for projectId={}, sectionId={}, stage={}, page={}, size={}",
                projectId, sectionId, stage, page, size);

        Pageable pageable = PageRequest.of(page, size, Sort.by("towerSequence").ascending());
        Page<TowerMaster> towerPage;
        if (sectionId != null) {
            towerPage = towerMasterRepository.findBySectionMaster_SectionIdAndDeletedDateIsNull(sectionId, pageable);
        } else if (projectId != null) {
            towerPage = towerMasterRepository
                    .findBySectionMaster_ProjectMaster_ProjectIdAndDeletedDateIsNull(projectId, pageable);
        } else {
            towerPage = towerMasterRepository.findByDeletedDateIsNull(pageable);
        }

        List<TowerReadinessResponseDto> content = towerPage.getContent().stream()
                .map(this::mapToReadinessDto)
                .filter(dto -> {
                    if ("FOUNDATION".equalsIgnoreCase(stage)) {
                        return Boolean.TRUE.equals(dto.getReady())
                                && !"COMPLETED".equalsIgnoreCase(dto.getFoundationStatus());
                    }
                    if ("ERECTION".equalsIgnoreCase(stage)) {
                        return "COMPLETED".equalsIgnoreCase(dto.getFoundationStatus())
                                && !"COMPLETED".equalsIgnoreCase(dto.getErectionStatus());
                    }
                    return true;
                })
                .toList();

        return ResponseEntity.ok(ApiResponseDto.builder()
                .success(true)
                .message("Tower readiness fetched successfully")
                .data(PagedResponseDto.of(content, towerPage))
                .build());
    }

    private TowerReadinessResponseDto mapToReadinessDto(TowerMaster tower) {
        SectionMaster section = tower.getSectionMaster();
        Long projectId = section.getProjectMaster().getProjectId();

        ProjectRules rules = projectRulesRepository
                .findByProjectMaster_ProjectIdAndDeletedDateIsNull(projectId)
                .orElseGet(ProjectRules::new);

        List<ActivityMaster> orderedActivities = activityMasterRepository.findByDeletedDateIsNullOrderByActivityIdAsc();

        Map<Long, TowerActivityStatus> activityStatusById = towerActivityRepository
                .findByTowerMaster_TowerIdAndDeletedDateIsNull(tower.getTowerId())
                .stream()
                .filter(ta -> ta.getActivityMaster() != null)
                .collect(Collectors.toMap(
                        ta -> ta.getActivityMaster().getActivityId(),
                        TowerActivity::getStatus,
                        (a, b) -> b));

        String surveyStatus = resolveActivityStatusInOrder(orderedActivities, activityStatusById, "survey");
        String foundationStatus = resolveActivityStatusInOrder(orderedActivities, activityStatusById, "foundation");
        String erectionStatus = resolveActivityStatusInOrder(orderedActivities, activityStatusById, "erection");
        String stringingStatus = resolveActivityStatusInOrder(orderedActivities, activityStatusById, "stringing");

        List<String> blockers = new ArrayList<>();

        // Always check that all prerequisite activities before Foundation (in ActivityMaster sequence) are COMPLETED
        for (ActivityMaster activity : orderedActivities) {
            String type = activity.getActivityType() != null ? activity.getActivityType().toLowerCase() : "";
            if (type.contains("foundation")) {
                break;
            }
            TowerActivityStatus status = activityStatusById.get(activity.getActivityId());
            if (status != TowerActivityStatus.COMPLETED) {
                blockers.add(activity.getActivityType() + " Pending");
            }
        }

        // Check active blockages in TowerBlockage
        List<TowerBlockage> activeBlockages = towerBlockageRepository
                .findByTowerActivity_TowerMaster_TowerIdAndDeletedDateIsNullAndBlockageStatusNot(
                        tower.getTowerId(), BlockageStatus.RESOLVED);
        for (TowerBlockage blockage : activeBlockages) {
            blockers.add(blockage.getBlockageReason());
        }

        boolean isCritical = towerDetailsRepository
                .findByTowerMaster_TowerIdAndDeletedDateIsNull(tower.getTowerId())
                .map(details -> Boolean.TRUE.equals(details.getIsCritical()))
                .orElse(false);

        return TowerReadinessResponseDto.builder()
                .towerId(tower.getTowerId())
                .sectionId(section.getSectionId())
                .sectionName(section.getFromAp() + "-" + section.getToAp())
                .projectId(projectId)
                .projectName(section.getProjectMaster().getProjectName())
                .towerName(tower.getTowerName())
                .sequenceNumber(tower.getTowerSequence())
                .isCritical(isCritical)
                .surveyStatus(surveyStatus)
                .foundationStatus(foundationStatus)
                .erectionStatus(erectionStatus)
                .stringingStatus(stringingStatus)
                .ready(blockers.isEmpty())
                .blockedReason(String.join(", ", blockers))
                .build();
    }

    private String resolveActivityStatusInOrder(
            List<ActivityMaster> orderedActivities,
            Map<Long, TowerActivityStatus> activityStatusById,
            String keyword) {
        return orderedActivities.stream()
                .filter(a -> a.getActivityType() != null && a.getActivityType().toLowerCase().contains(keyword))
                .map(a -> activityStatusById.getOrDefault(a.getActivityId(), TowerActivityStatus.PENDING).name())
                .findFirst()
                .orElse("NOT_STARTED");
    }
}
