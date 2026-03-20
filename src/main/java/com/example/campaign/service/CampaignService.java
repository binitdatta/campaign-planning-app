package com.example.campaign.service;

import com.example.campaign.domain.Campaign;
import com.example.campaign.dto.CampaignRequest;
import com.example.campaign.dto.CampaignResponse;
import com.example.campaign.dto.DashboardMetrics;
import com.example.campaign.dto.WhatIfResponse;
import com.example.campaign.repository.CampaignRepository;
import com.example.campaign.repository.DemandForecastRepository;
import com.example.campaign.repository.UploadAuditRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
@Transactional
public class CampaignService {
    private final CampaignRepository campaignRepository;
    private final DemandForecastRepository demandForecastRepository;
    private final UploadAuditRepository uploadAuditRepository;

    public CampaignService(CampaignRepository campaignRepository,
                           DemandForecastRepository demandForecastRepository,
                           UploadAuditRepository uploadAuditRepository) {
        this.campaignRepository = campaignRepository;
        this.demandForecastRepository = demandForecastRepository;
        this.uploadAuditRepository = uploadAuditRepository;
    }

    public List<CampaignResponse> findAll() {
        return campaignRepository.findAll().stream().map(this::toResponse).toList();
    }

    public CampaignResponse findById(Long id) {
        return toResponse(getCampaign(id));
    }

    public CampaignResponse create(CampaignRequest request) {
        Campaign campaign = new Campaign();
        apply(campaign, request, false);
        return toResponse(campaignRepository.save(campaign));
    }

    public CampaignResponse update(Long id, CampaignRequest request) {
        Campaign campaign = getCampaign(id);
        if (request.version() != null && campaign.getVersion() != null && !request.version().equals(campaign.getVersion())) {
            throw new OptimisticLockingFailureException("Campaign version mismatch. Reload the campaign before saving.");
        }
        apply(campaign, request, true);
        return toResponse(campaignRepository.save(campaign));
    }

    public DashboardMetrics dashboardMetrics() {
        long total = campaignRepository.count();
        long approved = campaignRepository.findByStatusOrderByLaunchDateDesc(com.example.campaign.domain.CampaignStatus.APPROVED).size();
        long forecasts = demandForecastRepository.count();
        BigDecimal totalBudget = campaignRepository.findAll().stream()
                .map(Campaign::getBudgetUsd)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return new DashboardMetrics(total, approved, forecasts, totalBudget, uploadAuditRepository.count());
    }

    @Transactional(readOnly = true)
    public WhatIfResponse calculateScenario(Long campaignId, int volumeChangePct, int budgetChangePct, int durationWeeks) {
        Campaign campaign = getCampaign(campaignId);
        BigDecimal volumeFactor = BigDecimal.valueOf(100 + volumeChangePct).divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP);
        BigDecimal budgetFactor = BigDecimal.valueOf(100 + budgetChangePct).divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP);
        int suggestedUnits = BigDecimal.valueOf(campaign.getTargetUnits()).multiply(volumeFactor).setScale(0, RoundingMode.HALF_UP).intValue();
        BigDecimal suggestedBudget = campaign.getBudgetUsd().multiply(budgetFactor).setScale(2, RoundingMode.HALF_UP);
        BigDecimal suggestedUnitCost = suggestedBudget.divide(BigDecimal.valueOf(suggestedUnits), 4, RoundingMode.HALF_UP);
        String risk = volumeChangePct > 20 || durationWeeks < campaign.getDurationWeeks() ? "HIGH" : (volumeChangePct > 10 ? "MEDIUM" : "LOW");
        String narrative = "Scenario recalculated from campaign '" + campaign.getTitle() + "'. Volume delta=" + volumeChangePct + "% , budget delta=" + budgetChangePct + "% , duration weeks=" + durationWeeks + ".";
        return new WhatIfResponse("What-If Scenario", suggestedUnits, suggestedBudget, suggestedUnitCost, risk, narrative);
    }

    private Campaign getCampaign(Long id) {
        return campaignRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("Campaign not found: " + id));
    }

    private void apply(Campaign campaign, CampaignRequest request, boolean update) {
        campaign.setCampaignCode(request.campaignCode());
        campaign.setTitle(request.title());
        campaign.setMoviePartner(request.moviePartner());
        campaign.setLaunchYear(request.launchYear());
        campaign.setLaunchQuarter(request.launchQuarter());
        campaign.setLaunchDate(request.launchDate());
        campaign.setDurationWeeks(request.durationWeeks());
        campaign.setTargetUnits(request.targetUnits());
        campaign.setBudgetUsd(request.budgetUsd());
        campaign.setTargetUnitCostUsd(request.targetUnitCostUsd());
        campaign.setStatus(request.status());
        campaign.setRiskLevel(request.riskLevel());
        campaign.setForecastConfidence(request.forecastConfidence());
        campaign.setSummary(request.summary());
    }

    private CampaignResponse toResponse(Campaign c) {
        return new CampaignResponse(c.getId(), c.getVersion(), c.getCampaignCode(), c.getTitle(), c.getMoviePartner(),
                c.getLaunchYear(), c.getLaunchQuarter(), c.getLaunchDate(), c.getDurationWeeks(), c.getTargetUnits(),
                c.getBudgetUsd(), c.getTargetUnitCostUsd(), c.getStatus(), c.getRiskLevel(), c.getForecastConfidence(),
                c.getSummary(), c.getCreatedAt(), c.getUpdatedAt());
    }
}
