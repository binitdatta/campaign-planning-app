package com.example.campaign.service;

import com.example.campaign.domain.DemandForecast;
import com.example.campaign.domain.UploadAudit;
import com.example.campaign.domain.UploadStatus;
import com.example.campaign.repository.DemandForecastRepository;
import com.example.campaign.repository.UploadAuditRepository;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

@Service
@Transactional
public class CsvUploadService {

    private static final Set<String> REQUIRED_HEADERS = Set.of(
            "region_code",
            "store_cluster",
            "campaign_family",
            "week_start_date",
            "forecast_units",
            "actual_units",
            "confidence_low",
            "confidence_high",
            "model_version",
            "source_system"
    );

    private final DemandForecastRepository demandForecastRepository;
    private final UploadAuditRepository uploadAuditRepository;

    public CsvUploadService(DemandForecastRepository demandForecastRepository,
                            UploadAuditRepository uploadAuditRepository) {
        this.demandForecastRepository = demandForecastRepository;
        this.uploadAuditRepository = uploadAuditRepository;
    }

    public UploadAudit processForecastCsv(MultipartFile file) {
        int processed = 0;
        int failed = 0;
        StringBuilder remarks = new StringBuilder();

        UploadAudit audit = new UploadAudit();
        audit.setFileName(resolveFileName(file));

        if (file == null || file.isEmpty()) {
            audit.setRecordsProcessed(0);
            audit.setRecordsFailed(1);
            audit.setStatus(UploadStatus.FAILED);
            audit.setRemarks("Uploaded file is empty.");
            return uploadAuditRepository.save(audit);
        }

        try (
                InputStreamReader reader = new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8);
                CSVParser parser = new CSVParser(
                        reader,
                        CSVFormat.DEFAULT.builder()
                                .setHeader()
                                .setSkipHeaderRecord(true)
                                .setIgnoreEmptyLines(true)
                                .setTrim(true)
                                .build()
                )
        ) {
            validateHeaders(parser.getHeaderMap());

            for (CSVRecord record : parser) {
                try {
                    DemandForecast forecast = buildOrUpdateForecast(record);
                    demandForecastRepository.save(forecast);
                    processed++;
                } catch (Exception rowEx) {
                    failed++;
                    appendRowError(remarks, record.getRecordNumber(), rowEx.getMessage());
                }
            }

        } catch (Exception e) {
            failed++;
            appendGeneralError(remarks, "File parse error", e.getMessage());
        }

        audit.setRecordsProcessed(processed);
        audit.setRecordsFailed(failed);
        audit.setStatus(resolveStatus(processed, failed));
        audit.setRemarks(remarks.isEmpty() ? "Upload completed." : remarks.toString());

        return uploadAuditRepository.save(audit);
    }

    private DemandForecast buildOrUpdateForecast(CSVRecord record) {
        String regionCode = getRequiredValue(record, "region_code");
        String storeCluster = getRequiredValue(record, "store_cluster");
        String campaignFamily = getRequiredValue(record, "campaign_family");
        LocalDate weekStartDate = LocalDate.parse(getRequiredValue(record, "week_start_date"));

        DemandForecast forecast = demandForecastRepository
                .findByRegionCodeAndWeekStartDateAndCampaignFamily(regionCode, weekStartDate, campaignFamily)
                .orElseGet(DemandForecast::new);

        forecast.setRegionCode(regionCode);
        forecast.setStoreCluster(storeCluster);
        forecast.setCampaignFamily(campaignFamily);
        forecast.setWeekStartDate(weekStartDate);
        forecast.setForecastUnits(parseRequiredInt(record, "forecast_units"));
        forecast.setActualUnits(parseNullableInt(getOptionalValue(record, "actual_units")));
        forecast.setConfidenceLow(parseRequiredInt(record, "confidence_low"));
        forecast.setConfidenceHigh(parseRequiredInt(record, "confidence_high"));
        forecast.setModelVersion(getRequiredValue(record, "model_version"));
        forecast.setSourceSystem(getRequiredValue(record, "source_system"));

        return forecast;
    }

    private void validateHeaders(Map<String, Integer> headerMap) {
        if (headerMap == null || headerMap.isEmpty()) {
            throw new IllegalArgumentException("CSV header row is missing.");
        }

        Set<String> normalizedHeaders = headerMap.keySet().stream()
                .map(this::normalizeHeader)
                .collect(java.util.stream.Collectors.toSet());

        for (String requiredHeader : REQUIRED_HEADERS) {
            if (!normalizedHeaders.contains(normalizeHeader(requiredHeader))) {
                throw new IllegalArgumentException("Missing required header: " + requiredHeader);
            }
        }
    }

    private String getRequiredValue(CSVRecord record, String columnName) {
        String value = getOptionalValue(record, columnName);
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Missing required value for column: " + columnName);
        }
        return value.trim();
    }

    private String getOptionalValue(CSVRecord record, String columnName) {
        String actualHeader = findMatchingHeader(record, columnName)
                .orElseThrow(() -> new IllegalArgumentException("Missing column in CSV: " + columnName));
        String value = record.get(actualHeader);
        return value == null ? null : value.trim();
    }

    private Optional<String> findMatchingHeader(CSVRecord record, String expectedColumnName) {
        String normalizedExpected = normalizeHeader(expectedColumnName);
        return record.toMap().keySet().stream()
                .filter(header -> normalizeHeader(header).equals(normalizedExpected))
                .findFirst();
    }

    private int parseRequiredInt(CSVRecord record, String columnName) {
        String value = getRequiredValue(record, columnName);
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(
                    "Invalid integer for column '" + columnName + "': " + value
            );
        }
    }

    private Integer parseNullableInt(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return Integer.valueOf(value.trim());
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Invalid integer value: " + value);
        }
    }

    private UploadStatus resolveStatus(int processed, int failed) {
        if (failed == 0) {
            return UploadStatus.SUCCESS;
        }
        if (processed > 0) {
            return UploadStatus.PARTIAL_SUCCESS;
        }
        return UploadStatus.FAILED;
    }

    private String resolveFileName(MultipartFile file) {
        if (file == null || file.getOriginalFilename() == null || file.getOriginalFilename().isBlank()) {
            return "upload.csv";
        }
        return file.getOriginalFilename().trim();
    }

    private void appendRowError(StringBuilder remarks, long rowNumber, String message) {
        if (!remarks.isEmpty()) {
            remarks.append(' ');
        }
        remarks.append("Row ")
                .append(rowNumber)
                .append(": ")
                .append(message)
                .append(';');
    }

    private void appendGeneralError(StringBuilder remarks, String prefix, String message) {
        if (!remarks.isEmpty()) {
            remarks.append(' ');
        }
        remarks.append(prefix)
                .append(": ")
                .append(message == null ? "Unknown error" : message)
                .append(';');
    }

    private String normalizeHeader(String header) {
        return header == null ? "" : header.trim().toLowerCase(Locale.ROOT);
    }
}