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
public class TowerReadinessItemDto {

    private Long towerId;
    private String towerName;
    private String nextActivity;
    private String workStatus;
    private String checksPassed;
    private List<String> pendingActivityList;
}
