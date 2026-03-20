package com.example.campaign.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;

@Entity
@Table(name = "campaign")
public class Campaign {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Version
    private Long version;

    @Column(name = "campaign_code", nullable = false, unique = true, length = 50)
    private String campaignCode;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(nullable = false, length = 100)
    private String moviePartner;

    @Column(nullable = false)
    private Integer launchYear;

    @Column(nullable = false)
    private Integer launchQuarter;

    @Column(nullable = false)
    private LocalDate launchDate;

    @Column(nullable = false)
    private Integer durationWeeks;

    @Column(nullable = false)
    private Integer targetUnits;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal budgetUsd;

    @Column(nullable = false, precision = 8, scale = 2)
    private BigDecimal targetUnitCostUsd;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private CampaignStatus status;

    @Column(name = "risk_level", nullable = false, length = 20)
    private String riskLevel;

    @Column(name = "forecast_confidence", nullable = false, precision = 5, scale = 2)
    private BigDecimal forecastConfidence;

    @Column(name = "markup_summary", length = 1000)
    private String summary;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt;

    @PrePersist
    void onCreate() {
        OffsetDateTime now = OffsetDateTime.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    void onUpdate() {
        this.updatedAt = OffsetDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getVersion() { return version; }
    public void setVersion(Long version) { this.version = version; }
    public String getCampaignCode() { return campaignCode; }
    public void setCampaignCode(String campaignCode) { this.campaignCode = campaignCode; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getMoviePartner() { return moviePartner; }
    public void setMoviePartner(String moviePartner) { this.moviePartner = moviePartner; }
    public Integer getLaunchYear() { return launchYear; }
    public void setLaunchYear(Integer launchYear) { this.launchYear = launchYear; }
    public Integer getLaunchQuarter() { return launchQuarter; }
    public void setLaunchQuarter(Integer launchQuarter) { this.launchQuarter = launchQuarter; }
    public LocalDate getLaunchDate() { return launchDate; }
    public void setLaunchDate(LocalDate launchDate) { this.launchDate = launchDate; }
    public Integer getDurationWeeks() { return durationWeeks; }
    public void setDurationWeeks(Integer durationWeeks) { this.durationWeeks = durationWeeks; }
    public Integer getTargetUnits() { return targetUnits; }
    public void setTargetUnits(Integer targetUnits) { this.targetUnits = targetUnits; }
    public BigDecimal getBudgetUsd() { return budgetUsd; }
    public void setBudgetUsd(BigDecimal budgetUsd) { this.budgetUsd = budgetUsd; }
    public BigDecimal getTargetUnitCostUsd() { return targetUnitCostUsd; }
    public void setTargetUnitCostUsd(BigDecimal targetUnitCostUsd) { this.targetUnitCostUsd = targetUnitCostUsd; }
    public CampaignStatus getStatus() { return status; }
    public void setStatus(CampaignStatus status) { this.status = status; }
    public String getRiskLevel() { return riskLevel; }
    public void setRiskLevel(String riskLevel) { this.riskLevel = riskLevel; }
    public BigDecimal getForecastConfidence() { return forecastConfidence; }
    public void setForecastConfidence(BigDecimal forecastConfidence) { this.forecastConfidence = forecastConfidence; }
    public String getSummary() { return summary; }
    public void setSummary(String summary) { this.summary = summary; }
    public OffsetDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(OffsetDateTime createdAt) { this.createdAt = createdAt; }
    public OffsetDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(OffsetDateTime updatedAt) { this.updatedAt = updatedAt; }
}
