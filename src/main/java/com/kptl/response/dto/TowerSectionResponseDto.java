package com.kptl.response.dto;

import java.util.List;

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
public class TowerSectionResponseDto {

    private Integer sectionsCreated;
    private Integer towersCreated;
    private List<SectionSummaryDto> sections;

    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SectionSummaryDto {
        private Long sectionId;
        private String fromAp;
        private String toAp;
        private Integer span;
        private Integer towerCount;
        private List<Long> towerIds;
    }
}
