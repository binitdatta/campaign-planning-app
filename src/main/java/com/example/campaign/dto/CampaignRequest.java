package com.example.campaign.dto;

import com.example.campaign.domain.CampaignStatus;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;

public record CampaignRequest(
        @NotBlank @Size(max = 50) String campaignCode,
        @NotBlank @Size(max = 200) String title,
        @NotBlank @Size(max = 100) String moviePartner,
        @NotNull @Min(2025) @Max(2035) Integer launchYear,
        @NotNull @Min(1) @Max(4) Integer launchQuarter,
        @NotNull LocalDate launchDate,
        @NotNull @Min(1) @Max(20) Integer durationWeeks,
        @NotNull @Min(1000) Integer targetUnits,
        @NotNull @DecimalMin("1000.00") BigDecimal budgetUsd,
        @NotNull @DecimalMin("0.01") BigDecimal targetUnitCostUsd,
        @NotNull CampaignStatus status,
        @NotBlank @Size(max = 20) String riskLevel,
        @NotNull @DecimalMin("0.00") @DecimalMax("100.00") BigDecimal forecastConfidence,
        @Size(max = 1000) String summary,
        Long version
) {}
