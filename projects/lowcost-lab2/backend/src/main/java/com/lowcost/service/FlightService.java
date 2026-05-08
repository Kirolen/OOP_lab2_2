package com.lowcost.service;

import com.lowcost.dto.flight.FlightPricePreviewDto;
import com.lowcost.dto.flight.FlightResponseDto;
import com.lowcost.entity.FlightEntity;
import com.lowcost.repository.FlightRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class FlightService {

    private final FlightRepository flightRepository;
    private final PricingService pricingService;

    public FlightService(FlightRepository flightRepository, PricingService pricingService) {
        this.flightRepository = flightRepository;
        this.pricingService = pricingService;
    }

    public List<FlightResponseDto> getFlights(String departureAirport, String arrivalAirport) {
        String departure = departureAirport == null ? "" : departureAirport.trim();
        String arrival = arrivalAirport == null ? "" : arrivalAirport.trim();

        List<FlightEntity> flights = flightRepository
                .findAllByStatusAndDepartureAirportContainingIgnoreCaseAndArrivalAirportContainingIgnoreCaseOrderByDepartureTimeAsc(
                        "SCHEDULED",
                        departure,
                        arrival
                );

        return flights.stream()
                .map(this::mapToResponseDto)
                .toList();
    }

    public FlightResponseDto getFlightById(Long id) {
        FlightEntity flight = flightRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Flight not found"));

        return mapToResponseDto(flight);
    }

    public FlightPricePreviewDto getPricePreview(Long flightId, Integer baggageCount, Boolean hasPriorityBoarding) {
        FlightEntity flight = flightRepository.findById(flightId)
                .orElseThrow(() -> new IllegalArgumentException("Flight not found"));

        return pricingService.previewTotalPrice(flight, baggageCount, hasPriorityBoarding);
    }

    private FlightResponseDto mapToResponseDto(FlightEntity flight) {
        return FlightResponseDto.builder()
                .id(flight.getId())
                .flightNumber(flight.getFlightNumber())
                .departureAirport(flight.getDepartureAirport())
                .arrivalAirport(flight.getArrivalAirport())
                .departureTime(flight.getDepartureTime())
                .arrivalTime(flight.getArrivalTime())
                .basePrice(flight.getBasePrice())
                .currentPrice(pricingService.calculateCurrentTicketPrice(flight))
                .totalSeats(flight.getTotalSeats())
                .availableSeats(flight.getAvailableSeats())
                .status(flight.getStatus())
                .build();
    }
}