package com.kptl.serviceimpl;

import java.util.ArrayList;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.kptl.entity.ProjectMaster;
import com.kptl.entity.SectionMaster;
import com.kptl.entity.SoilMaster;
import com.kptl.entity.StateMaster;
import com.kptl.entity.TerrainMaster;
import com.kptl.entity.TowerActivity;
import com.kptl.entity.TowerDetails;
import com.kptl.entity.TowerMaster;
import com.kptl.enums.BlockageStatus;
import com.kptl.enums.TowerActivityStatus;
import com.kptl.enums.WorkStatus;
import com.kptl.repository.ProjectMasterRepository;
import com.kptl.repository.SectionMasterRepository;
import com.kptl.repository.SoilMasterRepository;
import com.kptl.repository.StateMasterRepository;
import com.kptl.repository.TerrainMasterRepository;
import com.kptl.repository.TowerActivityRepository;
import com.kptl.repository.TowerBlockageRepository;
import com.kptl.repository.TowerDetailsRepository;
import com.kptl.repository.TowerMasterRepository;
import com.kptl.request.dto.AddTowersWithSectionsRequestDto;
import com.kptl.request.dto.AddTowersWithSectionsRequestDto.TowerItemDto;
import com.kptl.response.dto.ApiResponseDto;
import com.kptl.response.dto.SectionViewCardsDto;
import com.kptl.response.dto.SectionViewResponseDto;
import com.kptl.response.dto.TowerAlignmentDto;
import com.kptl.response.dto.TowerAlignmentItemDto;
import com.kptl.response.dto.TowerLastActivityDto;
import com.kptl.response.dto.TowerSectionResponseDto;
import com.kptl.response.dto.TowerSectionResponseDto.SectionSummaryDto;
import com.kptl.service.TowerService;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class TowerServiceImpl implements TowerService {

    private final ProjectMasterRepository projectMasterRepository;
    private final StateMasterRepository stateMasterRepository;
    private final SectionMasterRepository sectionMasterRepository;
    private final TowerMasterRepository towerMasterRepository;
    private final TowerDetailsRepository towerDetailsRepository;
    private final SoilMasterRepository soilMasterRepository;
    private final TerrainMasterRepository terrainMasterRepository;
    private final TowerActivityRepository towerActivityRepository;
    private final TowerBlockageRepository towerBlockageRepository;

    @Override
    @Transactional
    public ResponseEntity<ApiResponseDto> addTowersWithSections(
            HttpServletRequest request,
            AddTowersWithSectionsRequestDto dto) {

        if (dto.getProjectId() == null || dto.getStateId() == null) {
            return ResponseEntity.badRequest().body(ApiResponseDto.builder()
                    .success(false)
                    .message("projectId and stateId are required")
                    .build());
        }

        if (dto.getTowers() == null || dto.getTowers().isEmpty()) {
            return ResponseEntity.badRequest().body(ApiResponseDto.builder()
                    .success(false)
                    .message("towers list cannot be empty")
                    .build());
        }

        ProjectMaster project = projectMasterRepository.findById(dto.getProjectId())
                .orElseThrow(() -> new IllegalArgumentException("Project not found with id: " + dto.getProjectId()));

        StateMaster state = stateMasterRepository.findById(dto.getStateId())
                .orElseThrow(() -> new IllegalArgumentException("State not found with id: " + dto.getStateId()));

        // Group towers into sections using isStartAp and isEndAp flags
        List<List<TowerItemDto>> groupedSections = new ArrayList<>();
        List<TowerItemDto> currentSection = null;

        for (TowerItemDto tower : dto.getTowers()) {
            boolean isStart = Boolean.TRUE.equals(tower.getIsStartAp());
            boolean isEnd = Boolean.TRUE.equals(tower.getIsEndAp());

            if (isStart) {
                if (currentSection != null) {
                    throw new IllegalArgumentException(
                            "New startAP tower '" + tower.getTowerName() + "' encountered before previous section was closed with endAP");
                }
                currentSection = new ArrayList<>();
            }

            if (currentSection == null) {
                throw new IllegalArgumentException(
                        "Tower '" + tower.getTowerName() + "' appears before any startAP tower");
            }

            currentSection.add(tower);

            if (isEnd) {
                groupedSections.add(currentSection);
                currentSection = null;
            }
        }

        if (currentSection != null) {
            throw new IllegalArgumentException("Last section was not closed with an endAP tower");
        }

        List<SectionSummaryDto> sectionSummaries = new ArrayList<>();
        int totalTowersCreated = 0;

        for (List<TowerItemDto> sectionTowers : groupedSections) {
            TowerItemDto startTower = sectionTowers.get(0);
            TowerItemDto endTower = sectionTowers.get(sectionTowers.size() - 1);

            SectionMaster section = new SectionMaster();
            section.setProjectMaster(project);
            section.setStateMaster(state);
            section.setFromAp(startTower.getTowerName());
            section.setToAp(endTower.getTowerName());
            section.setSpan(startTower.getSpan() != null ? startTower.getSpan() : Math.max(0, sectionTowers.size() - 1));
            section.setStringingMethod(startTower.getStringingMethod());
            section.setWorkStatus(startTower.getWorkStatus() != null ? startTower.getWorkStatus() : WorkStatus.PENDING);
            section.setStartDate(startTower.getStartDate());
            section.setEndDate(startTower.getEndDate());

            SectionMaster savedSection = sectionMasterRepository.save(section);

            List<Long> towerIds = new ArrayList<>();
            int sequenceCounter = 1;

            for (TowerItemDto item : sectionTowers) {
                TowerMaster tower = new TowerMaster();
                tower.setSectionMaster(savedSection);
                tower.setTowerName(item.getTowerName());
                tower.setTowerSequence(item.getTowerSequence() != null ? item.getTowerSequence() : sequenceCounter);
                tower.setTowerType(item.getTowerType());
                tower.setTowerCategory(item.getTowerCategory());
                tower.setTowerExtension(item.getTowerExtension());
                tower.setLongitude(item.getLongitude());
                tower.setLatitude(item.getLatitude());
                tower.setIsStartAp(Boolean.TRUE.equals(item.getIsStartAp()));
                tower.setIsEndAp(Boolean.TRUE.equals(item.getIsEndAp()));
                tower.setWorkStatus(item.getWorkStatus() != null ? item.getWorkStatus() : WorkStatus.PENDING);

                TowerMaster savedTower = towerMasterRepository.save(tower);
                towerIds.add(savedTower.getTowerId());

                TowerDetails details = new TowerDetails();
                details.setTowerMaster(savedTower);

                if (item.getSoilId() != null) {
                    SoilMaster soil = soilMasterRepository.findById(item.getSoilId())
                            .orElseThrow(() -> new IllegalArgumentException("Soil not found with id: " + item.getSoilId()));
                    details.setSoilMaster(soil);
                }

                if (item.getTerrainId() != null) {
                    TerrainMaster terrain = terrainMasterRepository.findById(item.getTerrainId())
                            .orElseThrow(() -> new IllegalArgumentException("Terrain not found with id: " + item.getTerrainId()));
                    details.setTerrainMaster(terrain);
                }

                details.setCoastalType(item.getCoastalType());
                if (item.getRequiredSkill() != null) {
                    try {
                        ObjectMapper jackson2Mapper = new ObjectMapper();
                        details.setRequiredSkill(jackson2Mapper.readTree(item.getRequiredSkill().toString()));
                    } catch (Exception e) {
                        throw new IllegalArgumentException("Invalid requiredSkill JSON for tower: " + item.getTowerName(), e);
                    }
                }
                details.setIsCritical(Boolean.TRUE.equals(item.getIsCritical()));
                details.setCriticalReason(item.getCriticalReason());

                towerDetailsRepository.save(details);

                sequenceCounter++;
                totalTowersCreated++;
            }

            sectionSummaries.add(SectionSummaryDto.builder()
                    .sectionId(savedSection.getSectionId())
                    .fromAp(savedSection.getFromAp())
                    .toAp(savedSection.getToAp())
                    .span(savedSection.getSpan())
                    .towerCount(towerIds.size())
                    .towerIds(towerIds)
                    .build());
        }

        TowerSectionResponseDto responseData = TowerSectionResponseDto.builder()
                .sectionsCreated(sectionSummaries.size())
                .towersCreated(totalTowersCreated)
                .sections(sectionSummaries)
                .build();

        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponseDto.builder()
                .success(true)
                .message("Sections, towers, and tower details created successfully")
                .data(responseData)
                .build());
    }

    @Override
    public ResponseEntity<ApiResponseDto> getSectionView(HttpServletRequest request, Long sectionId) {
        log.info("TowerServiceImpl: fetching section view for sectionId={}", sectionId);

        SectionMaster section = sectionMasterRepository.findById(sectionId)
                .filter(s -> s.getDeletedDate() == null)
                .orElseThrow(() -> new IllegalArgumentException("Section not found with id: " + sectionId));

        List<TowerMaster> towers = towerMasterRepository
                .findBySectionMaster_SectionIdAndDeletedDateIsNullOrderByTowerSequenceAsc(sectionId);

        long totalTowers = towers.size();
        long completedTowers = towers.stream()
                .filter(t -> t.getWorkStatus() == WorkStatus.COMPLETED)
                .count();

        SectionViewCardsDto sectionViewCards = SectionViewCardsDto.builder()
                .totalTowers(totalTowers)
                .completedTowers(completedTowers)
                .stringingStatus(section.getStringingStatus())
                .build();

        long readyCount = towerActivityRepository
                .countByTowerMaster_SectionMaster_SectionIdAndStatusAndDeletedDateIsNull(
                        sectionId, TowerActivityStatus.READY);

        long blockedCount = towerBlockageRepository
                .countBlockedTowersBySectionId(sectionId, BlockageStatus.RESOLVED);

        List<TowerAlignmentItemDto> towerItems = towers.stream()
                .map(tower -> {
                    Long towerId = tower.getTowerId();
                    boolean isAp = Boolean.TRUE.equals(tower.getIsStartAp()) || Boolean.TRUE.equals(tower.getIsEndAp());
                    boolean isCritical = towerDetailsRepository
                            .findByTowerMaster_TowerIdAndDeletedDateIsNull(towerId)
                            .map(details -> Boolean.TRUE.equals(details.getIsCritical()))
                            .orElse(false);

                    TowerLastActivityDto lastActivity = towerActivityRepository
                            .findTopByTowerMaster_TowerIdAndDeletedDateIsNullOrderByUpdatedDateDescTowerActivityIdDesc(towerId)
                            .map(ta -> TowerLastActivityDto.builder()
                                    .activityName(ta.getActivityMaster() != null ? ta.getActivityMaster().getActivityType() : null)
                                    .status(ta.getStatus())
                                    .build())
                            .orElse(null);

                    return TowerAlignmentItemDto.builder()
                            .towerId(towerId)
                            .towerName(tower.getTowerName())
                            .isAp(isAp)
                            .isCritical(isCritical)
                            .activityStatus(lastActivity)
                            .build();
                })
                .toList();

        TowerAlignmentDto towerAlignment = TowerAlignmentDto.builder()
                .totalTowers(totalTowers)
                .completedTowers(completedTowers)
                .ready(readyCount)
                .blockedCount(blockedCount)
                .towers(towerItems)
                .build();

        SectionViewResponseDto response = SectionViewResponseDto.builder()
                .sectionViewCards(sectionViewCards)
                .towerAlignment(towerAlignment)
                .build();

        log.info("TowerServiceImpl: section view fetched for sectionId={}, totalTowers={}, completedTowers={}",
                sectionId, totalTowers, completedTowers);

        return ResponseEntity.ok(ApiResponseDto.builder()
                .success(true)
                .message("Section view fetched successfully")
                .data(response)
                .build());
    }
}
