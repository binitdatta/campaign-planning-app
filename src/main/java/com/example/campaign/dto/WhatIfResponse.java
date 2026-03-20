package com.example.campaign.dto;

import java.math.BigDecimal;

public record WhatIfResponse(
        String scenarioName,
        Integer suggestedUnits,
        BigDecimal suggestedBudgetUsd,
        BigDecimal suggestedUnitCostUsd,
        String riskLevel,
        String narrative
) {}
