package com.kptl.request.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class CreateProjectRequestDto {

    @NotBlank(message = "Project name is required")
    @Size(max = 255, message = "Project name cannot exceed 255 characters")
    private String projectName;

    @NotBlank(message = "Project code is required")
    @Size(max = 50, message = "Project code cannot exceed 50 characters")
    private String projectCode;

    @Size(max = 50, message = "SAP project ID cannot exceed 50 characters")
    private String sapProjectId;

    @NotBlank(message = "Client name is required")
    @Size(max = 255, message = "Client name cannot exceed 255 characters")
    private String clientName;

    @NotNull(message = "Voltage level is required")
    @Positive(message = "Voltage level must be greater than zero")
    private Integer voltageLevel;

    @NotNull(message = "Project length is required")
    @DecimalMin(value = "0.001",
            message = "Project length must be at least 0.001 KM")
    @Digits(integer = 7, fraction = 3,
            message = "Project length must have maximum 7 integer and 3 decimal digits")
    private BigDecimal lengthInKm;

    @NotNull(message = "Planned start date is required")
    private Instant plannedStartDate;

    @NotNull(message = "Planned end date is required")
    private Instant plannedEndDate;

    private Instant actualStartDate;

    private Instant actualEndDate;

    private String projectStatus = "PENDING";

    // Multiple states assigned to project
    @NotEmpty(message = "At least one state must be selected")
    private List<
            @NotNull(message = "State ID cannot be null")
            @Positive(message = "Invalid state ID")
            Long> stateIds;

    // Multiple users assigned to project
    @NotEmpty(message = "At least one user must be assigned")
    private List<
            @NotNull(message = "User ID cannot be null")
            @Positive(message = "Invalid user ID")
            Long> userIds;

    @AssertTrue(message = "Planned end date must be on or after planned start date")
    public boolean isPlannedEndDateValid() {

        if (plannedStartDate == null || plannedEndDate == null) {
            return true;
        }

        return !plannedEndDate.isBefore(plannedStartDate);
    }

    @AssertTrue(message = "Actual end date must be on or after actual start date")
    public boolean isActualEndDateValid() {

        if (actualStartDate == null || actualEndDate == null) {
            return true;
        }

        return !actualEndDate.isBefore(actualStartDate);
    }
}