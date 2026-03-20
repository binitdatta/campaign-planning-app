USE campaign_planning_db;

INSERT INTO campaign (version, campaign_code, title, movie_partner, launch_year, launch_quarter, launch_date, duration_weeks, target_units, budget_usd, target_unit_cost_usd, status, risk_level, forecast_confidence, markup_summary)
VALUES
(0, 'HM-Q1-2027-DISNEY', 'Q1 2027 California Disney Surprise Toy', 'Disney', 2027, 1, '2027-01-15', 8, 8000000, 3600000.00, 0.45, 'MODELING', 'MEDIUM', 89.50, 'California launch aligned to movie release with phased restaurant deployment.'),
(0, 'HM-Q2-2027-PIXAR', 'Q2 2027 Pixar Family Campaign', 'Pixar', 2027, 2, '2027-04-10', 6, 6200000, 2790000.00, 0.45, 'APPROVED', 'LOW', 92.00, 'Balanced demand outlook with stable supplier capacity.'),
(0, 'HM-Q3-2027-HERO', 'Q3 2027 Hero Adventure Campaign', 'Hero Studios', 2027, 3, '2027-07-12', 7, 7100000, 3266000.00, 0.46, 'DRAFT', 'MEDIUM', 85.75, 'Pending final media release calendar and regional demand sign-off.');

INSERT INTO demand_forecast (version, region_code, store_cluster, campaign_family, week_start_date, forecast_units, actual_units, confidence_low, confidence_high, model_version, source_system)
VALUES
(0, 'US-CA-SFO', 'California Bay Area', 'Disney', '2026-12-28', 725000, NULL, 650000, 790000, 'azure-ml-v5.2', 'MCD-API'),
(0, 'US-CA-LAX', 'California Los Angeles', 'Disney', '2026-12-28', 910000, NULL, 830000, 990000, 'azure-ml-v5.2', 'MCD-API'),
(0, 'US-CA-SAN', 'California San Diego', 'Disney', '2026-12-28', 430000, NULL, 390000, 470000, 'azure-ml-v5.2', 'MCD-API'),
(0, 'US-CA-SFO', 'California Bay Area', 'Disney', '2027-01-04', 760000, NULL, 690000, 830000, 'azure-ml-v5.2', 'MCD-API'),
(0, 'US-CA-LAX', 'California Los Angeles', 'Disney', '2027-01-04', 945000, NULL, 870000, 1035000, 'azure-ml-v5.2', 'MCD-API'),
(0, 'US-CA-SAN', 'California San Diego', 'Disney', '2027-01-04', 455000, NULL, 410000, 500000, 'azure-ml-v5.2', 'MCD-API'),
(0, 'US-CA-SFO', 'California Bay Area', 'Pixar', '2027-03-31', 610000, NULL, 550000, 680000, 'azure-ml-v5.2', 'MCD-API');

INSERT INTO upload_audit (file_name, records_processed, records_failed, status, remarks)
VALUES
('mcd_demand_forecast_seed.csv', 7, 0, 'SUCCESS', 'Initial seed data loaded for the California campaign demo.');
