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
public class TowerAlignmentItemDto {

    private Long towerId;
    private String towerName;
    private Boolean isAp;
    private Boolean isCritical;
    private TowerLastActivityDto activityStatus;
}
