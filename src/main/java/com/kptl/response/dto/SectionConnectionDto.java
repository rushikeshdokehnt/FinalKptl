package com.kptl.response.dto;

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
public class SectionConnectionDto {

    private Long fromSectionId;
    private String fromSectionCode;
    private long fromSectionCompletedTowers;
    private long fromSectionTotalTowers;
    private Long toSectionId;
    private String toSectionCode;
    private long toSectionCompletedTowers;
    private long toSectionTotalTowers;
    private String stringingStretch;
    private String readiness;
    private String pendingTowerRange;
    private boolean isReady;
}
