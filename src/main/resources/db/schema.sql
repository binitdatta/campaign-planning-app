CREATE DATABASE IF NOT EXISTS campaign_planning_db;
USE campaign_planning_db;

DROP TABLE IF EXISTS upload_audit;
DROP TABLE IF EXISTS demand_forecast;
DROP TABLE IF EXISTS campaign;

CREATE TABLE campaign (
    id BIGINT NOT NULL AUTO_INCREMENT,
    version BIGINT NOT NULL DEFAULT 0,
    campaign_code VARCHAR(50) NOT NULL,
    title VARCHAR(200) NOT NULL,
    movie_partner VARCHAR(100) NOT NULL,
    launch_year INT NOT NULL,
    launch_quarter INT NOT NULL,
    launch_date DATE NOT NULL,
    duration_weeks INT NOT NULL,
    target_units INT NOT NULL,
    budget_usd DECIMAL(12,2) NOT NULL,
    target_unit_cost_usd DECIMAL(8,2) NOT NULL,
    status VARCHAR(20) NOT NULL,
    risk_level VARCHAR(20) NOT NULL,
    forecast_confidence DECIMAL(5,2) NOT NULL,
    markup_summary VARCHAR(1000),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT pk_campaign PRIMARY KEY (id),
    CONSTRAINT uk_campaign_code UNIQUE (campaign_code)
);

CREATE TABLE demand_forecast (
    id BIGINT NOT NULL AUTO_INCREMENT,
    version BIGINT NOT NULL DEFAULT 0,
    region_code VARCHAR(30) NOT NULL,
    store_cluster VARCHAR(50) NOT NULL,
    campaign_family VARCHAR(100) NOT NULL,
    week_start_date DATE NOT NULL,
    forecast_units INT NOT NULL,
    actual_units INT NULL,
    confidence_low INT NOT NULL,
    confidence_high INT NOT NULL,
    model_version VARCHAR(50) NOT NULL,
    source_system VARCHAR(50) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_demand_forecast PRIMARY KEY (id),
    CONSTRAINT uk_forecast_region_week_campaign UNIQUE (region_code, week_start_date, campaign_family)
);

CREATE TABLE upload_audit (
    id BIGINT NOT NULL AUTO_INCREMENT,
    file_name VARCHAR(255) NOT NULL,
    records_processed INT NOT NULL,
    records_failed INT NOT NULL,
    status VARCHAR(20) NOT NULL,
    remarks VARCHAR(1000),
    uploaded_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_upload_audit PRIMARY KEY (id)
);
