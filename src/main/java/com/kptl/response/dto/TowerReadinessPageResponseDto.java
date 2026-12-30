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
public class TowerReadinessPageResponseDto {

    private TowerReadinessFiltersDto towerRedinessFilters;
    private PagedResponseDto<List<TowerReadinessItemDto>> towerData;
}
