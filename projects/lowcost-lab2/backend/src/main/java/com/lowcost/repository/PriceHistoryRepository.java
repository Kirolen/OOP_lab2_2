package com.lowcost.repository;

import com.lowcost.entity.PriceHistoryEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PriceHistoryRepository extends JpaRepository<PriceHistoryEntity, Long> {
    List<PriceHistoryEntity> findAllByFlight_IdOrderByCreatedAtDesc(Long flightId);
}