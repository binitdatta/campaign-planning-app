package com.example.campaign.controller;

import com.example.campaign.service.CampaignService;
import com.example.campaign.service.ForecastService;
import com.example.campaign.repository.UploadAuditRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class ViewController {
    private final CampaignService campaignService;
    private final ForecastService forecastService;
    private final UploadAuditRepository uploadAuditRepository;

    public ViewController(CampaignService campaignService,
                          ForecastService forecastService,
                          UploadAuditRepository uploadAuditRepository) {
        this.campaignService = campaignService;
        this.forecastService = forecastService;
        this.uploadAuditRepository = uploadAuditRepository;
    }

    @GetMapping("/home")
    public String home(Model model) {
        model.addAttribute("metrics", campaignService.dashboardMetrics());
        return "home";
    }

    @GetMapping("/workbench")
    public String workbench(@RequestParam(defaultValue = "1") Long campaignId, Model model) {
        model.addAttribute("campaigns", campaignService.findAll());
        model.addAttribute("selectedCampaign", campaignService.findById(campaignId));
        model.addAttribute("forecasts", forecastService.recentForecasts());
        model.addAttribute("uploads", uploadAuditRepository.findTop10ByOrderByUploadedAtDesc());
        return "workbench";
    }
}
