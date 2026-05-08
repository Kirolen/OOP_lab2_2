package com.lowcost.controller;

import com.lowcost.dto.flight.FlightPricePreviewDto;
import com.lowcost.dto.flight.FlightResponseDto;
import com.lowcost.service.FlightService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class FlightController {

    private final FlightService flightService;

    public FlightController(FlightService flightService) {
        this.flightService = flightService;
    }

    @GetMapping("/api/flights")
    public List<FlightResponseDto> getFlights(
            @RequestParam(required = false) String departureAirport,
            @RequestParam(required = false) String arrivalAirport
    ) {
        return flightService.getFlights(departureAirport, arrivalAirport);
    }

    @GetMapping("/api/flights/{id}")
    public FlightResponseDto getFlightById(@PathVariable Long id) {
        return flightService.getFlightById(id);
    }

    @GetMapping("/api/flights/{id}/price-preview")
    public FlightPricePreviewDto getPricePreview(
            @PathVariable Long id,
            @RequestParam(defaultValue = "0") Integer baggageCount,
            @RequestParam(defaultValue = "false") Boolean priority
    ) {
        return flightService.getPricePreview(id, baggageCount, priority);
    }
}