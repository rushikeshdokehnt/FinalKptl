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
public class DependencySuggestedOrderDto {

    private int rank;
    private Long sectionId;
    private String sectionCode;
    private String sectionName;
    private String nextAction;
    private long remainingTowers;
}
