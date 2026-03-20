package com.example.campaign.repository;

import com.example.campaign.domain.UploadAudit;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface UploadAuditRepository extends JpaRepository<UploadAudit, Long> {
    List<UploadAudit> findTop10ByOrderByUploadedAtDesc();
}
