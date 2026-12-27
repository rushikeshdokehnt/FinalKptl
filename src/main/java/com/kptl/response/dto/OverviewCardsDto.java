package com.kptl.response.dto;

import java.math.BigDecimal;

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
public class OverviewCardsDto {

    private long totalTowers;
    private long totalSections;
    private BigDecimal lengthInKm;
    private Double stringing;
}
