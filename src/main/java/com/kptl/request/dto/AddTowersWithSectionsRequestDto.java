package com.kptl.request.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import com.kptl.enums.StringingMethod;
import com.kptl.enums.WorkStatus;

import lombok.Getter;
import lombok.Setter;
import tools.jackson.databind.JsonNode;

@Getter
@Setter
public class AddTowersWithSectionsRequestDto {

    private Long projectId;
    private Long stateId;
    private List<TowerItemDto> towers;

    @Getter
    @Setter
    public static class TowerItemDto {
        // TowerMaster fields
        private String towerName;
        private Integer towerSequence;
        private String towerType;
        private String towerCategory;
        private BigDecimal towerExtension;
        private BigDecimal longitude;
        private BigDecimal latitude;
        private Boolean isStartAp = false;
        private Boolean isEndAp = false;

        // SectionMaster optional fields (read from startAP tower)
        private Integer span;
        private StringingMethod stringingMethod;
        private WorkStatus workStatus;
        private Instant startDate;
        private Instant endDate;

        // TowerDetails fields
        private Long soilId;
        private Long terrainId;
        private String coastalType;
        private JsonNode requiredSkill;
        private Boolean isCritical = false;
        private String criticalReason;
    }
}
