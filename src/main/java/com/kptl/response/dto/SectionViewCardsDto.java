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
public class SectionViewCardsDto {

    private long totalTowers;
    private long completedTowers;
    private WorkStatus stringingStatus;
}
