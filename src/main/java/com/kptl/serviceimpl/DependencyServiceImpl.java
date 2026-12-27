package com.kptl.serviceimpl;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.kptl.entity.ActivityMaster;
import com.kptl.entity.ProjectMaster;
import com.kptl.entity.SectionMaster;
import com.kptl.entity.TowerActivity;
import com.kptl.entity.TowerBlockage;
import com.kptl.entity.TowerMaster;
import com.kptl.enums.BlockageStatus;
import com.kptl.enums.TowerActivityStatus;
import com.kptl.enums.WorkStatus;
import com.kptl.repository.ActivityMasterRepository;
import com.kptl.repository.ProjectMasterRepository;
import com.kptl.repository.SectionMasterRepository;
import com.kptl.repository.TowerActivityRepository;
import com.kptl.repository.TowerBlockageRepository;
import com.kptl.repository.TowerMasterRepository;
import com.kptl.response.dto.ApiResponseDto;
import com.kptl.response.dto.DependencySuggestedOrderDto;
import com.kptl.response.dto.PagedResponseDto;
import com.kptl.response.dto.SectionConnectionDto;
import com.kptl.response.dto.SectionWiseDependencyResponseDto;
import com.kptl.response.dto.TowerPairDependencyDto;
import com.kptl.response.dto.TowerWiseDependencyResponseDto;
import com.kptl.service.DependencyService;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class DependencyServiceImpl implements DependencyService {

    private final ProjectMasterRepository projectMasterRepository;
    private final SectionMasterRepository sectionMasterRepository;
    private final TowerMasterRepository towerMasterRepository;
    private final ActivityMasterRepository activityMasterRepository;
    private final TowerActivityRepository towerActivityRepository;
    private final TowerBlockageRepository towerBlockageRepository;

    @Override
    public ResponseEntity<ApiResponseDto> getDependencies(
            HttpServletRequest request,
            Long projectId,
            Long sectionId,
            String filter,
            int page,
            int size) {

        log.info("DependencyServiceImpl: fetching dependencies for projectId={}, sectionId={}, filter={}, page={}, size={}",
                projectId, sectionId, filter, page, size);

        ProjectMaster project = projectMasterRepository.findById(projectId)
                .filter(p -> p.getDeletedDate() == null)
                .orElseThrow(() -> new IllegalArgumentException("Project not found with id: " + projectId));

        List<SectionMaster> allSections = sectionMasterRepository
                .findByProjectMaster_ProjectIdAndDeletedDateIsNullOrderBySectionIdAsc(projectId);

        if ("sectionwise".equalsIgnoreCase(filter)) {
            return buildSectionWiseResponse(project, allSections, page, size);
        }

        List<SectionMaster> targetSections = sectionId != null
                ? allSections.stream().filter(s -> sectionId.equals(s.getSectionId())).toList()
                : allSections;

        return buildTowerWiseResponse(project, allSections, targetSections, page, size);
    }

    private ResponseEntity<ApiResponseDto> buildTowerWiseResponse(
            ProjectMaster project,
            List<SectionMaster> allSections,
            List<SectionMaster> targetSections,
            int page,
            int size) {

        List<ActivityMaster> orderedActivities = activityMasterRepository.findByDeletedDateIsNullOrderByActivityIdAsc();
        Map<Long, String> sectionCodeMap = buildSectionCodeMap(allSections);

        List<SectionCandidate> candidates = new ArrayList<>();
        List<TowerPairDependencyDto> allPairs = new ArrayList<>();

        for (SectionMaster section : targetSections) {
            Long secId = section.getSectionId();
            String secCode = sectionCodeMap.getOrDefault(secId, "S" + secId);
            List<TowerMaster> towers = towerMasterRepository
                    .findBySectionMaster_SectionIdAndDeletedDateIsNullOrderByTowerSequenceAsc(secId);

            Map<Long, TowerState> stateMap = new HashMap<>();
            long remainingTowers = 0;
            boolean sectionHasBlockage = false;
            String firstReadyAction = null;

            for (TowerMaster tower : towers) {
                TowerState state = evaluateTowerState(tower, orderedActivities);
                stateMap.put(tower.getTowerId(), state);
                if (!state.completed) {
                    remainingTowers++;
                    if (state.blocked) {
                        sectionHasBlockage = true;
                    } else if (firstReadyAction == null) {
                        firstReadyAction = "Complete " + state.nextActivityName + " at " + tower.getTowerName();
                    }
                }
            }

            if (remainingTowers > 0) {
                candidates.add(new SectionCandidate(
                        secId,
                        secCode,
                        section.getFromAp() + "-" + section.getToAp(),
                        firstReadyAction != null ? firstReadyAction : "Resolve blockage in " + secCode,
                        remainingTowers,
                        sectionHasBlockage));
            }

            int priorityCounter = 1;
            for (int i = 0; i < towers.size() - 1; i++) {
                TowerMaster t1 = towers.get(i);
                TowerMaster t2 = towers.get(i + 1);
                TowerState s1 = stateMap.get(t1.getTowerId());
                TowerState s2 = stateMap.get(t2.getTowerId());

                String pairLabel = t1.getTowerName() + " ↔ " + t2.getTowerName();
                String priority;
                String status;
                String workToDoFirst;
                String alsoNeeded;

                if (s1.completed && s2.completed) {
                    priority = "Completed";
                    status = "COMPLETED";
                    workToDoFirst = "Both towers completed";
                    alsoNeeded = "—";
                } else if (s1.blocked || s2.blocked) {
                    priority = "On hold";
                    status = "ON_HOLD";
                    if (s1.blocked) {
                        workToDoFirst = t1.getTowerName() + " · " + s1.blockageReason;
                        alsoNeeded = s2.completed ? "Other tower completed"
                                : (s2.blocked ? t2.getTowerName() + " · " + s2.blockageReason
                                        : "Complete " + s2.nextActivityName + " at " + t2.getTowerName());
                    } else {
                        workToDoFirst = t2.getTowerName() + " · " + s2.blockageReason;
                        alsoNeeded = s1.completed ? "Other tower completed"
                                : "Complete " + s1.nextActivityName + " at " + t1.getTowerName();
                    }
                } else if (!s1.completed && !s2.completed) {
                    priority = secCode + " · #" + priorityCounter++;
                    status = "READY";
                    workToDoFirst = "Complete " + s1.nextActivityName + " at " + t1.getTowerName();
                    alsoNeeded = "Complete " + s2.nextActivityName + " at " + t2.getTowerName();
                } else if (!s1.completed) {
                    priority = secCode + " · #" + priorityCounter++;
                    status = "READY";
                    workToDoFirst = "Complete " + s1.nextActivityName + " at " + t1.getTowerName();
                    alsoNeeded = "Other tower completed";
                } else {
                    priority = secCode + " · #" + priorityCounter++;
                    status = "READY";
                    workToDoFirst = "Complete " + s2.nextActivityName + " at " + t2.getTowerName();
                    alsoNeeded = "Other tower completed";
                }

                allPairs.add(TowerPairDependencyDto.builder()
                        .sectionId(secId)
                        .sectionCode(secCode)
                        .priority(priority)
                        .status(status)
                        .towerPair(pairLabel)
                        .fromTowerId(t1.getTowerId())
                        .toTowerId(t2.getTowerId())
                        .workToDoFirst(workToDoFirst)
                        .alsoNeeded(alsoNeeded)
                        .build());
            }
        }

        candidates.sort(Comparator
                .comparing((SectionCandidate c) -> c.hasBlockage)
                .thenComparingLong(c -> c.remainingTowers));

        List<DependencySuggestedOrderDto> suggestedOrder = new ArrayList<>();
        for (int i = 0; i < candidates.size(); i++) {
            SectionCandidate c = candidates.get(i);
            suggestedOrder.add(DependencySuggestedOrderDto.builder()
                    .rank(i + 1)
                    .sectionId(c.sectionId)
                    .sectionCode(c.sectionCode)
                    .sectionName(c.sectionName)
                    .nextAction(c.nextAction)
                    .remainingTowers(c.remainingTowers)
                    .build());
        }

        long totalElements = allPairs.size();
        int safeSize = Math.max(1, size);
        int safePage = Math.max(0, page);
        int fromIndex = Math.min(safePage * safeSize, allPairs.size());
        int toIndex = Math.min(fromIndex + safeSize, allPairs.size());
        List<TowerPairDependencyDto> pagedPairs = allPairs.subList(fromIndex, toIndex);

        TowerWiseDependencyResponseDto data = TowerWiseDependencyResponseDto.builder()
                .projectId(project.getProjectId())
                .projectName(project.getProjectName())
                .suggestedOrder(suggestedOrder)
                .towerPairs(PagedResponseDto.of(pagedPairs, safePage, safeSize, totalElements))
                .build();

        return ResponseEntity.ok(ApiResponseDto.builder()
                .success(true)
                .message("Tower dependencies fetched successfully")
                .data(data)
                .build());
    }

    private ResponseEntity<ApiResponseDto> buildSectionWiseResponse(
            ProjectMaster project,
            List<SectionMaster> sections,
            int page,
            int size) {

        Map<Long, String> sectionCodeMap = buildSectionCodeMap(sections);
        List<SectionConnectionDto> connections = new ArrayList<>();

        for (int i = 0; i < sections.size() - 1; i++) {
            SectionMaster s1 = sections.get(i);
            SectionMaster s2 = sections.get(i + 1);

            List<TowerMaster> t1List = towerMasterRepository
                    .findBySectionMaster_SectionIdAndDeletedDateIsNullOrderByTowerSequenceAsc(s1.getSectionId());
            List<TowerMaster> t2List = towerMasterRepository
                    .findBySectionMaster_SectionIdAndDeletedDateIsNullOrderByTowerSequenceAsc(s2.getSectionId());

            long s1Completed = t1List.stream().filter(t -> t.getWorkStatus() == WorkStatus.COMPLETED).count();
            long s2Completed = t2List.stream().filter(t -> t.getWorkStatus() == WorkStatus.COMPLETED).count();

            String s1Code = sectionCodeMap.get(s1.getSectionId());
            String s2Code = sectionCodeMap.get(s2.getSectionId());

            boolean s1Ready = t1List.isEmpty() || s1Completed == t1List.size();
            boolean s2Ready = t2List.isEmpty() || s2Completed == t2List.size();
            boolean isReady = s1Ready && s2Ready;

            String readiness;
            if (isReady) {
                readiness = "Ready for stringing";
            } else if (!s1Ready && !s2Ready) {
                readiness = "Waiting on " + s1Code + " and " + s2Code;
            } else if (!s1Ready) {
                readiness = "Waiting on " + s1Code;
            } else {
                readiness = "Waiting on " + s2Code;
            }

            List<TowerMaster> pendingTowers = new ArrayList<>();
            t1List.stream().filter(t -> t.getWorkStatus() != WorkStatus.COMPLETED).forEach(pendingTowers::add);
            t2List.stream().filter(t -> t.getWorkStatus() != WorkStatus.COMPLETED).forEach(pendingTowers::add);

            String pendingRange = "—";
            if (!pendingTowers.isEmpty()) {
                String first = pendingTowers.get(0).getTowerName();
                String last = pendingTowers.get(pendingTowers.size() - 1).getTowerName();
                pendingRange = first.equals(last) ? first : first + "–" + last;
            }

            connections.add(SectionConnectionDto.builder()
                    .fromSectionId(s1.getSectionId())
                    .fromSectionCode(s1Code)
                    .fromSectionCompletedTowers(s1Completed)
                    .fromSectionTotalTowers(t1List.size())
                    .toSectionId(s2.getSectionId())
                    .toSectionCode(s2Code)
                    .toSectionCompletedTowers(s2Completed)
                    .toSectionTotalTowers(t2List.size())
                    .stringingStretch(s1.getFromAp() + " ↔ " + s2.getToAp())
                    .readiness(readiness)
                    .pendingTowerRange(pendingRange)
                    .isReady(isReady)
                    .build());
        }

        long totalElements = connections.size();
        int safeSize = Math.max(1, size);
        int safePage = Math.max(0, page);
        int fromIndex = Math.min(safePage * safeSize, connections.size());
        int toIndex = Math.min(fromIndex + safeSize, connections.size());
        List<SectionConnectionDto> pagedConnections = connections.subList(fromIndex, toIndex);

        SectionWiseDependencyResponseDto data = SectionWiseDependencyResponseDto.builder()
                .projectId(project.getProjectId())
                .projectName(project.getProjectName())
                .totalConnections(connections.size())
                .sectionConnections(pagedConnections)
                .build();

        return ResponseEntity.ok(ApiResponseDto.builder()
                .success(true)
                .message("Section connections fetched successfully")
                .data(PagedResponseDto.of(data, safePage, safeSize, totalElements))
                .build());
    }

    private TowerState evaluateTowerState(TowerMaster tower, List<ActivityMaster> orderedActivities) {
        Optional<TowerBlockage> activeBlockage = towerBlockageRepository
                .findFirstByTowerActivity_TowerMaster_TowerIdAndDeletedDateIsNullAndBlockageStatusNotOrderByBlockageStartDateDesc(
                        tower.getTowerId(), BlockageStatus.RESOLVED);

        if (activeBlockage.isPresent()) {
            return new TowerState(false, true, activeBlockage.get().getBlockageReason(), null);
        }

        if (tower.getWorkStatus() == WorkStatus.COMPLETED) {
            return new TowerState(true, false, null, null);
        }

        List<TowerActivity> activities = towerActivityRepository
                .findByTowerMaster_TowerIdAndDeletedDateIsNull(tower.getTowerId());

        Set<Long> completedActivityIds = activities.stream()
                .filter(ta -> ta.getStatus() == TowerActivityStatus.COMPLETED && ta.getActivityMaster() != null)
                .map(ta -> ta.getActivityMaster().getActivityId())
                .collect(Collectors.toSet());

        for (ActivityMaster activity : orderedActivities) {
            if (!completedActivityIds.contains(activity.getActivityId())) {
                return new TowerState(false, false, null, activity.getActivityType());
            }
        }

        return new TowerState(true, false, null, null);
    }

    private Map<Long, String> buildSectionCodeMap(List<SectionMaster> sections) {
        Map<Long, String> map = new HashMap<>();
        for (int i = 0; i < sections.size(); i++) {
            map.put(sections.get(i).getSectionId(), String.format("S%02d", i + 1));
        }
        return map;
    }

    private record TowerState(boolean completed, boolean blocked, String blockageReason, String nextActivityName) {
    }

    private record SectionCandidate(
            Long sectionId,
            String sectionCode,
            String sectionName,
            String nextAction,
            long remainingTowers,
            boolean hasBlockage) {
    }
}
