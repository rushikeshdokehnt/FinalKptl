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
public class ProjectHealthResponseDto {

    private long totalProjects;
    private long onTrack;
    private long atRisk;
    private long delayed;
}
