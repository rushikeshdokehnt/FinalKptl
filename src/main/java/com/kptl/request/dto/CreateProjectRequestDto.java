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

    @NotNull(message = "Start date is required")
    private Instant startDate;

    @NotNull(message = "Target completion date is required")
    private Instant targetCompletionDate;

    private Instant actualCompletionDate;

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

    @AssertTrue(message = "Target completion date must be on or after start date")
    public boolean isTargetCompletionDateValid() {

        if (startDate == null || targetCompletionDate == null) {
            return true;
        }

        return !targetCompletionDate.isBefore(startDate);
    }

    @AssertTrue(message = "Actual completion date must be on or after start date")
    public boolean isActualCompletionDateValid() {

        if (startDate == null || actualCompletionDate == null) {
            return true;
        }

        return !actualCompletionDate.isBefore(startDate);
    }
}