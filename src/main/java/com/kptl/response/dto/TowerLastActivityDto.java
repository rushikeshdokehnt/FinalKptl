package com.kptl.response.dto;

import com.kptl.enums.TowerActivityStatus;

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
public class TowerLastActivityDto {

    private String activityName;
    private TowerActivityStatus status;
}
