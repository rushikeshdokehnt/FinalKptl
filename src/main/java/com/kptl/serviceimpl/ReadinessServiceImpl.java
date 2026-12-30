package com.kptl.serviceimpl;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.kptl.entity.ActivityMaster;
import com.kptl.entity.TowerActivity;
import com.kptl.entity.TowerBlockage;
import com.kptl.entity.TowerMaster;
import com.kptl.enums.BlockageStatus;
import com.kptl.enums.TowerActivityStatus;
import com.kptl.enums.WorkStatus;
import com.kptl.repository.ActivityMasterRepository;
import com.kptl.repository.TowerActivityRepository;
import com.kptl.repository.TowerBlockageRepository;
import com.kptl.repository.TowerDetailsRepository;
import com.kptl.repository.TowerMasterRepository;
import com.kptl.response.dto.ApiResponseDto;
import com.kptl.response.dto.PagedResponseDto;
import com.kptl.response.dto.TowerReadinessFiltersDto;
import com.kptl.response.dto.TowerReadinessItemDto;
import com.kptl.response.dto.TowerReadinessPageResponseDto;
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
    private final ActivityMasterRepository activityMasterRepository;

    @Override
    public ResponseEntity<ApiResponseDto> getReadiness(
            HttpServletRequest request,
            Long projectId,
            Long sectionId,
            String towerRedinessFilters,
            Long activityId,
            String searchTowerName,
            int page,
            int size) {

        log.info("ReadinessServiceImpl: fetching readiness for projectId={}, sectionId={}, filter={}, activityId={}, search={}",
                projectId, sectionId, towerRedinessFilters, activityId, searchTowerName);

        List<TowerMaster> towers = sectionId != null
                ? towerMasterRepository.findBySectionMaster_ProjectMaster_ProjectIdAndSectionMaster_SectionIdAndDeletedDateIsNullOrderByTowerSequenceAsc(
                        projectId, sectionId)
                : towerMasterRepository.findBySectionMaster_ProjectMaster_ProjectIdAndDeletedDateIsNullOrderBySectionMaster_SectionIdAscTowerSequenceAsc(
                        projectId);

        if (searchTowerName != null && !searchTowerName.isBlank()) {
            String query = searchTowerName.trim().toLowerCase();
            towers = towers.stream()
                    .filter(t -> t.getTowerName() != null && t.getTowerName().toLowerCase().contains(query))
                    .toList();
        }

        List<ActivityMaster> orderedActivities = activityMasterRepository.findByDeletedDateIsNullOrderByActivityIdAsc();

        List<EvaluatedTower> evaluated = towers.stream()
                .map(tower -> evaluateTower(tower, orderedActivities))
                .filter(ev -> activityId == null || ev.pendingActivityIds.contains(activityId))
                .toList();

        long readyCount = 0;
        long conditionalCount = 0;
        long blockedCount = 0;
        long completedCount = 0;

        for (EvaluatedTower ev : evaluated) {
            switch (ev.item.getWorkStatus()) {
                case "COMPLETED" -> completedCount++;
                case "READY" -> readyCount++;
                case "CONDITIONAL" -> conditionalCount++;
                default -> blockedCount++;
            }
        }

        TowerReadinessFiltersDto filterCounts = TowerReadinessFiltersDto.builder()
                .all(evaluated.size())
                .ready(readyCount)
                .conditional(conditionalCount)
                .blocked(blockedCount)
                .completed(completedCount)
                .build();

        List<TowerReadinessItemDto> filteredItems = evaluated.stream()
                .map(ev -> ev.item)
                .filter(item -> towerRedinessFilters == null
                        || towerRedinessFilters.isBlank()
                        || "ALL".equalsIgnoreCase(towerRedinessFilters)
                        || item.getWorkStatus().equalsIgnoreCase(towerRedinessFilters))
                .toList();

        int safePage = Math.max(0, page);
        int safeSize = Math.max(1, size);
        long totalElements = filteredItems.size();
        int fromIndex = Math.min(safePage * safeSize, filteredItems.size());
        int toIndex = Math.min(fromIndex + safeSize, filteredItems.size());
        List<TowerReadinessItemDto> pagedList = filteredItems.subList(fromIndex, toIndex);

        TowerReadinessPageResponseDto response = TowerReadinessPageResponseDto.builder()
                .towerRedinessFilters(filterCounts)
                .towerData(PagedResponseDto.of(pagedList, safePage, safeSize, totalElements))
                .build();

        return ResponseEntity.ok(ApiResponseDto.builder()
                .success(true)
                .message("Tower readiness fetched successfully")
                .data(response)
                .build());
    }

    private EvaluatedTower evaluateTower(TowerMaster tower, List<ActivityMaster> orderedActivities) {
        Map<Long, TowerActivityStatus> activityStatusById = towerActivityRepository
                .findByTowerMaster_TowerIdAndDeletedDateIsNull(tower.getTowerId())
                .stream()
                .filter(ta -> ta.getActivityMaster() != null)
                .collect(Collectors.toMap(
                        ta -> ta.getActivityMaster().getActivityId(),
                        TowerActivity::getStatus,
                        (a, b) -> b));

        List<TowerBlockage> activeBlockages = towerBlockageRepository
                .findByTowerActivity_TowerMaster_TowerIdAndDeletedDateIsNullAndBlockageStatusNot(
                        tower.getTowerId(), BlockageStatus.RESOLVED);

        boolean isCritical = towerDetailsRepository
                .findByTowerMaster_TowerIdAndDeletedDateIsNull(tower.getTowerId())
                .map(details -> Boolean.TRUE.equals(details.getIsCritical()))
                .orElse(false);

        int totalChecks = orderedActivities.size();
        int passedChecks = 0;
        boolean preFoundationCompleted = true;
        boolean inPreFoundation = true;

        List<String> pendingNames = new ArrayList<>();
        List<Long> pendingIds = new ArrayList<>();
        String nextActivity = null;

        for (ActivityMaster activity : orderedActivities) {
            String type = activity.getActivityType() != null ? activity.getActivityType().toLowerCase() : "";
            if (type.contains("foundation")) {
                inPreFoundation = false;
            }
            TowerActivityStatus status = activityStatusById.get(activity.getActivityId());
            if (status == TowerActivityStatus.COMPLETED) {
                passedChecks++;
            } else {
                if (nextActivity == null) {
                    nextActivity = activity.getActivityType();
                }
                pendingNames.add(activity.getActivityType());
                pendingIds.add(activity.getActivityId());
                if (inPreFoundation) {
                    preFoundationCompleted = false;
                }
            }
        }

        for (TowerBlockage blockage : activeBlockages) {
            if (blockage.getBlockageReason() != null && !blockage.getBlockageReason().isBlank()) {
                pendingNames.add(blockage.getBlockageReason());
            }
        }

        String workStatus;
        if (tower.getWorkStatus() == WorkStatus.COMPLETED || (totalChecks > 0 && passedChecks == totalChecks)) {
            workStatus = "COMPLETED";
        } else if (!activeBlockages.isEmpty() || !preFoundationCompleted) {
            workStatus = "BLOCKED";
        } else if (isCritical) {
            workStatus = "CONDITIONAL";
        } else {
            workStatus = "READY";
        }

        TowerReadinessItemDto item = TowerReadinessItemDto.builder()
                .towerId(tower.getTowerId())
                .towerName(tower.getTowerName())
                .nextActivity(nextActivity)
                .workStatus(workStatus)
                .checksPassed(passedChecks + "/" + totalChecks)
                .pendingActivityList(pendingNames)
                .build();

        return new EvaluatedTower(item, pendingIds);
    }

    private record EvaluatedTower(TowerReadinessItemDto item, List<Long> pendingActivityIds) {
    }
}
