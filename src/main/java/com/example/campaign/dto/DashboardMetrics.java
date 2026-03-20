package com.example.campaign.dto;

import java.math.BigDecimal;

public record DashboardMetrics(
        long totalCampaigns,
        long approvedCampaigns,
        long forecastRows,
        BigDecimal totalBudgetUsd,
        long uploads
) {}
