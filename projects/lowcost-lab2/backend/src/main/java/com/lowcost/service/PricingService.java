package com.lowcost.service;

import com.lowcost.dto.flight.FlightPricePreviewDto;
import com.lowcost.entity.FlightEntity;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDateTime;

@Service
public class PricingService {

    @Value("${pricing.baggage.price}")
    private BigDecimal baggagePricePerUnit;

    @Value("${pricing.priority.price}")
    private BigDecimal priorityPrice;

    @Value("${pricing.occupancy.max-surcharge}")
    private double occupancyMaxSurcharge;

    @Value("${pricing.departure.window-days}")
    private long departureWindowDays;

    @Value("${pricing.departure.max-surcharge}")
    private double departureMaxSurcharge;

    public BigDecimal calculateCurrentTicketPrice(FlightEntity flight) {
        BigDecimal base = flight.getBasePrice() != null ? flight.getBasePrice() : BigDecimal.ZERO;

        double occupancySurcharge = calculateOccupancySurcharge(flight);
        double departureSurcharge = calculateDepartureSurcharge(flight);

        double multiplier = 1.0 + occupancySurcharge + departureSurcharge;

        return base.multiply(BigDecimal.valueOf(multiplier))
                .setScale(2, RoundingMode.HALF_UP);
    }

    public FlightPricePreviewDto previewTotalPrice(FlightEntity flight,
                                                   Integer baggageCount,
                                                   Boolean hasPriorityBoarding) {
        int normalizedBaggageCount = baggageCount == null || baggageCount < 0 ? 0 : baggageCount;
        boolean priority = hasPriorityBoarding != null && hasPriorityBoarding;

        BigDecimal currentTicketPrice = calculateCurrentTicketPrice(flight);
        BigDecimal baggagePrice = baggagePricePerUnit
                .multiply(BigDecimal.valueOf(normalizedBaggageCount))
                .setScale(2, RoundingMode.HALF_UP);

        BigDecimal finalPriorityPrice = priority
                ? priorityPrice.setScale(2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);

        BigDecimal totalPrice = currentTicketPrice
                .add(baggagePrice)
                .add(finalPriorityPrice)
                .setScale(2, RoundingMode.HALF_UP);

        return FlightPricePreviewDto.builder()
                .flightId(flight.getId())
                .currentTicketPrice(currentTicketPrice)
                .baggageCount(normalizedBaggageCount)
                .baggagePrice(baggagePrice)
                .hasPriorityBoarding(priority)
                .priorityPrice(finalPriorityPrice)
                .totalPrice(totalPrice)
                .build();
    }

    private double calculateOccupancySurcharge(FlightEntity flight) {
        if (flight.getTotalSeats() == null || flight.getTotalSeats() <= 0 || flight.getAvailableSeats() == null) {
            return 0.0;
        }

        double occupiedRatio =
                (double) (flight.getTotalSeats() - flight.getAvailableSeats()) / flight.getTotalSeats();

        if (occupiedRatio < 0) {
            return 0.0;
        }

        return Math.min(occupancyMaxSurcharge, occupiedRatio * occupancyMaxSurcharge);
    }

    private double calculateDepartureSurcharge(FlightEntity flight) {
        if (flight.getDepartureTime() == null) {
            return 0.0;
        }

        long daysUntilDeparture = Math.max(
                Duration.between(LocalDateTime.now(), flight.getDepartureTime()).toDays(),
                0
        );

        if (daysUntilDeparture >= departureWindowDays) {
            return 0.0;
        }

        double ratio = (double) (departureWindowDays - daysUntilDeparture) / departureWindowDays;
        return Math.min(departureMaxSurcharge, ratio * departureMaxSurcharge);
    }
}