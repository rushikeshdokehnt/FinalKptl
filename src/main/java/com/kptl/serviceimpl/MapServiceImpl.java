package com.kptl.serviceimpl;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.kptl.entity.TowerMaster;
import com.kptl.repository.TowerDetailsRepository;
import com.kptl.repository.TowerMasterRepository;
import com.kptl.response.dto.ApiResponseDto;
import com.kptl.response.dto.MapTowerDto;
import com.kptl.service.MapService;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class MapServiceImpl implements MapService {

    private final TowerMasterRepository towerMasterRepository;
    private final TowerDetailsRepository towerDetailsRepository;

    @Override
    public ResponseEntity<ApiResponseDto> getMapTowers(HttpServletRequest request, Long projectId, Long sectionId) {
        log.info("MapServiceImpl: fetching map towers for projectId={}, sectionId={}", projectId, sectionId);

        List<TowerMaster> towers;
        if (projectId != null && sectionId != null) {
            towers = towerMasterRepository
                    .findBySectionMaster_ProjectMaster_ProjectIdAndSectionMaster_SectionIdAndDeletedDateIsNullOrderByTowerSequenceAsc(
                            projectId, sectionId);
        } else if (projectId != null) {
            towers = towerMasterRepository
                    .findBySectionMaster_ProjectMaster_ProjectIdAndDeletedDateIsNullOrderBySectionMaster_SectionIdAscTowerSequenceAsc(
                            projectId);
        } else if (sectionId != null) {
            towers = towerMasterRepository
                    .findBySectionMaster_SectionIdAndDeletedDateIsNullOrderByTowerSequenceAsc(sectionId);
        } else {
            towers = towerMasterRepository
                    .findByDeletedDateIsNullOrderBySectionMaster_ProjectMaster_ProjectIdAscSectionMaster_SectionIdAscTowerSequenceAsc();
        }

        List<MapTowerDto> response = towers.stream()
                .map(tower -> MapTowerDto.builder()
                        .projectId(tower.getSectionMaster() != null && tower.getSectionMaster().getProjectMaster() != null
                                ? tower.getSectionMaster().getProjectMaster().getProjectId()
                                : null)
                        .sectionId(tower.getSectionMaster() != null ? tower.getSectionMaster().getSectionId() : null)
                        .towerId(tower.getTowerId())
                        .latitude(tower.getLatitude())
                        .longitude(tower.getLongitude())
                        .sequenceNumber(tower.getTowerSequence())
                        .category(tower.getTowerCategory())
                        .isAp(Boolean.TRUE.equals(tower.getIsStartAp()) || Boolean.TRUE.equals(tower.getIsEndAp()))
                        .isCritical(towerDetailsRepository
                                .findByTowerMaster_TowerIdAndDeletedDateIsNull(tower.getTowerId())
                                .map(details -> Boolean.TRUE.equals(details.getIsCritical()))
                                .orElse(false))
                        .towerType(tower.getTowerType())
                        .towerName(tower.getTowerName())
                        .build())
                .toList();

        log.info("MapServiceImpl: fetched {} map towers for projectId={}, sectionId={}",
                response.size(), projectId, sectionId);

        return ResponseEntity.ok(ApiResponseDto.builder()
                .success(true)
                .message("Map towers fetched successfully")
                .data(response)
                .build());
    }
}
