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
public class MapTowerDto {

    private Long projectId;
    private Long sectionId;
    private Long towerId;
    private BigDecimal latitude;
    private BigDecimal longitude;
    private Integer sequenceNumber;
    private String category;
    private Boolean isAp;
    private Boolean isCritical;
    private String towerType;
    private String towerName;
}
