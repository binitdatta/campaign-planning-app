package com.example.campaign.domain;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.OffsetDateTime;

@Entity
@Table(name = "demand_forecast",
       uniqueConstraints = @UniqueConstraint(name = "uk_forecast_region_week_campaign",
       columnNames = {"region_code", "week_start_date", "campaign_family"}))
public class DemandForecast {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Version
    private Long version;

    @Column(name = "region_code", nullable = false, length = 30)
    private String regionCode;

    @Column(name = "store_cluster", nullable = false, length = 50)
    private String storeCluster;

    @Column(name = "campaign_family", nullable = false, length = 100)
    private String campaignFamily;

    @Column(name = "week_start_date", nullable = false)
    private LocalDate weekStartDate;

    @Column(name = "forecast_units", nullable = false)
    private Integer forecastUnits;

    @Column(name = "actual_units")
    private Integer actualUnits;

    @Column(name = "confidence_low", nullable = false)
    private Integer confidenceLow;

    @Column(name = "confidence_high", nullable = false)
    private Integer confidenceHigh;

    @Column(name = "model_version", nullable = false, length = 50)
    private String modelVersion;

    @Column(name = "source_system", nullable = false, length = 50)
    private String sourceSystem;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    @PrePersist
    void onCreate() { this.createdAt = OffsetDateTime.now(); }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getVersion() { return version; }
    public void setVersion(Long version) { this.version = version; }
    public String getRegionCode() { return regionCode; }
    public void setRegionCode(String regionCode) { this.regionCode = regionCode; }
    public String getStoreCluster() { return storeCluster; }
    public void setStoreCluster(String storeCluster) { this.storeCluster = storeCluster; }
    public String getCampaignFamily() { return campaignFamily; }
    public void setCampaignFamily(String campaignFamily) { this.campaignFamily = campaignFamily; }
    public LocalDate getWeekStartDate() { return weekStartDate; }
    public void setWeekStartDate(LocalDate weekStartDate) { this.weekStartDate = weekStartDate; }
    public Integer getForecastUnits() { return forecastUnits; }
    public void setForecastUnits(Integer forecastUnits) { this.forecastUnits = forecastUnits; }
    public Integer getActualUnits() { return actualUnits; }
    public void setActualUnits(Integer actualUnits) { this.actualUnits = actualUnits; }
    public Integer getConfidenceLow() { return confidenceLow; }
    public void setConfidenceLow(Integer confidenceLow) { this.confidenceLow = confidenceLow; }
    public Integer getConfidenceHigh() { return confidenceHigh; }
    public void setConfidenceHigh(Integer confidenceHigh) { this.confidenceHigh = confidenceHigh; }
    public String getModelVersion() { return modelVersion; }
    public void setModelVersion(String modelVersion) { this.modelVersion = modelVersion; }
    public String getSourceSystem() { return sourceSystem; }
    public void setSourceSystem(String sourceSystem) { this.sourceSystem = sourceSystem; }
    public OffsetDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(OffsetDateTime createdAt) { this.createdAt = createdAt; }
}
