package com.example.campaign.repository;

import com.example.campaign.domain.DemandForecast;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface DemandForecastRepository extends JpaRepository<DemandForecast, Long> {
    List<DemandForecast> findTop50ByOrderByWeekStartDateDesc();
    List<DemandForecast> findByCampaignFamilyIgnoreCaseOrderByWeekStartDateDesc(String campaignFamily);
    Optional<DemandForecast> findByRegionCodeAndWeekStartDateAndCampaignFamily(String regionCode, LocalDate weekStartDate, String campaignFamily);
}
