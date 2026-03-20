package com.example.campaign.controller;

import com.example.campaign.domain.UploadAudit;
import com.example.campaign.repository.UploadAuditRepository;
import com.example.campaign.service.CsvUploadService;
import com.example.campaign.service.ForecastService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/forecasts")
public class ForecastUploadRestController {
    private final CsvUploadService csvUploadService;
    private final ForecastService forecastService;
    private final UploadAuditRepository uploadAuditRepository;

    public ForecastUploadRestController(CsvUploadService csvUploadService,
                                        ForecastService forecastService,
                                        UploadAuditRepository uploadAuditRepository) {
        this.csvUploadService = csvUploadService;
        this.forecastService = forecastService;
        this.uploadAuditRepository = uploadAuditRepository;
    }

    @GetMapping
    public Object recentForecasts() {
        return forecastService.recentForecasts();
    }

    @PostMapping(value = "/upload", consumes = "multipart/form-data")
    @ResponseStatus(HttpStatus.CREATED)
    public UploadAudit upload(@RequestPart("file") MultipartFile file) {
        return csvUploadService.processForecastCsv(file);
    }

    @GetMapping("/uploads")
    public List<UploadAudit> uploads() {
        return uploadAuditRepository.findTop10ByOrderByUploadedAtDesc();
    }
}
