package com.example.campaign.controller;

import com.example.campaign.dto.CampaignRequest;
import com.example.campaign.dto.CampaignResponse;
import com.example.campaign.dto.DashboardMetrics;
import com.example.campaign.dto.WhatIfResponse;
import com.example.campaign.service.CampaignService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/campaigns")
public class CampaignRestController {
    private final CampaignService campaignService;

    public CampaignRestController(CampaignService campaignService) {
        this.campaignService = campaignService;
    }

    @GetMapping
    public List<CampaignResponse> all() {
        return campaignService.findAll();
    }

    @GetMapping("/{id}")
    public CampaignResponse byId(@PathVariable Long id) {
        return campaignService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CampaignResponse create(@Valid @RequestBody CampaignRequest request) {
        return campaignService.create(request);
    }

    @PutMapping("/{id}")
    public CampaignResponse update(@PathVariable Long id, @Valid @RequestBody CampaignRequest request) {
        return campaignService.update(id, request);
    }

    @GetMapping("/dashboard/metrics")
    public DashboardMetrics dashboardMetrics() {
        return campaignService.dashboardMetrics();
    }

    @GetMapping("/{id}/what-if")
    public WhatIfResponse whatIf(@PathVariable Long id,
                                 @RequestParam(defaultValue = "0") int volumeChangePct,
                                 @RequestParam(defaultValue = "0") int budgetChangePct,
                                 @RequestParam(defaultValue = "8") int durationWeeks) {
        return campaignService.calculateScenario(id, volumeChangePct, budgetChangePct, durationWeeks);
    }
}
