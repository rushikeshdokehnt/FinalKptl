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
public class TowerPairDependencyDto {

    private Long sectionId;
    private String sectionCode;
    private String priority;
    private String status;
    private String towerPair;
    private Long fromTowerId;
    private Long toTowerId;
    private String workToDoFirst;
    private String alsoNeeded;
}
