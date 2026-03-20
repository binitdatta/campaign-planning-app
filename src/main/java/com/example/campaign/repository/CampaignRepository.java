package com.example.campaign.repository;

import com.example.campaign.domain.Campaign;
import com.example.campaign.domain.CampaignStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CampaignRepository extends JpaRepository<Campaign, Long> {
    Optional<Campaign> findByCampaignCode(String campaignCode);
    List<Campaign> findByStatusOrderByLaunchDateDesc(CampaignStatus status);
}
