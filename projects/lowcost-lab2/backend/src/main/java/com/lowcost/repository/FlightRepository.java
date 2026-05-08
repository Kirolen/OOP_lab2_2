package com.lowcost.repository;

import com.lowcost.entity.FlightEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FlightRepository extends JpaRepository<FlightEntity, Long> {

    List<FlightEntity> findAllByStatusOrderByDepartureTimeAsc(String status);

    List<FlightEntity> findAllByStatusAndDepartureAirportContainingIgnoreCaseAndArrivalAirportContainingIgnoreCaseOrderByDepartureTimeAsc(
            String status,
            String departureAirport,
            String arrivalAirport
    );
}