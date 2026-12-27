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
public class TowerAlignmentDto {

    private long totalTowers;
    private long completedTowers;
    private long ready;
    private long blockedCount;
    private List<TowerAlignmentItemDto> towers;
}
