package com.example.campaign.dto;

import com.example.campaign.domain.CampaignStatus;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;

public record CampaignResponse(
        Long id,
        Long version,
        String campaignCode,
        String title,
        String moviePartner,
        Integer launchYear,
        Integer launchQuarter,
        LocalDate launchDate,
        Integer durationWeeks,
        Integer targetUnits,
        BigDecimal budgetUsd,
        BigDecimal targetUnitCostUsd,
        CampaignStatus status,
        String riskLevel,
        BigDecimal forecastConfidence,
        String summary,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {}
