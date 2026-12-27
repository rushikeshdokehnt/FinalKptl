package com.kptl.response.dto;

import com.kptl.enums.WorkStatus;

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
public class SectionWiseExecutionDto {

    private Long sectionId;
    private String sectionName;
    private String towerRange;
    private long totalTowers;
    private long surveyCompleteCount;
    private long rowClearanceCount;
    private long foundationCompleteCount;
    private long erectionCompleteCount;
    private long earthingCompleteCount;
    private WorkStatus stringingStatus;
}
