package com.example.campaign.service;

import com.example.campaign.domain.DemandForecast;
import com.example.campaign.repository.DemandForecastRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class ForecastService {
    private final DemandForecastRepository demandForecastRepository;

    public ForecastService(DemandForecastRepository demandForecastRepository) {
        this.demandForecastRepository = demandForecastRepository;
    }

    public List<DemandForecast> recentForecasts() {
        return demandForecastRepository.findTop50ByOrderByWeekStartDateDesc();
    }
}
