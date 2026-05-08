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

    @Value("${pricing.occupancy.threshold1}")
    private double occupancyThreshold1;

    @Value("${pricing.occupancy.multiplier1}")
    private double occupancyMultiplier1;

    @Value("${pricing.occupancy.threshold2}")
    private double occupancyThreshold2;

    @Value("${pricing.occupancy.multiplier2}")
    private double occupancyMultiplier2;

    @Value("${pricing.departure.days-threshold1}")
    private long departureDaysThreshold1;

    @Value("${pricing.departure.multiplier1}")
    private double departureMultiplier1;

    @Value("${pricing.departure.days-threshold2}")
    private long departureDaysThreshold2;

    @Value("${pricing.departure.multiplier2}")
    private double departureMultiplier2;

    public BigDecimal calculateCurrentTicketPrice(FlightEntity flight) {
        BigDecimal price = flight.getBasePrice() != null ? flight.getBasePrice() : BigDecimal.ZERO;

        price = applyOccupancyPricing(flight, price);
        price = applyDeparturePricing(flight, price);

        return price.setScale(2, RoundingMode.HALF_UP);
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

    private BigDecimal applyOccupancyPricing(FlightEntity flight, BigDecimal currentPrice) {
        if (flight.getTotalSeats() == null || flight.getTotalSeats() <= 0 || flight.getAvailableSeats() == null) {
            return currentPrice;
        }

        double occupiedRatio =
                (double) (flight.getTotalSeats() - flight.getAvailableSeats()) / flight.getTotalSeats();

        if (occupiedRatio >= occupancyThreshold2) {
            return currentPrice.multiply(BigDecimal.valueOf(occupancyMultiplier2));
        }

        if (occupiedRatio >= occupancyThreshold1) {
            return currentPrice.multiply(BigDecimal.valueOf(occupancyMultiplier1));
        }

        return currentPrice;
    }

    private BigDecimal applyDeparturePricing(FlightEntity flight, BigDecimal currentPrice) {
        if (flight.getDepartureTime() == null) {
            return currentPrice;
        }

        long daysUntilDeparture = Duration.between(LocalDateTime.now(), flight.getDepartureTime()).toDays();

        if (daysUntilDeparture <= departureDaysThreshold2) {
            return currentPrice.multiply(BigDecimal.valueOf(departureMultiplier2));
        }

        if (daysUntilDeparture <= departureDaysThreshold1) {
            return currentPrice.multiply(BigDecimal.valueOf(departureMultiplier1));
        }

        return currentPrice;
    }
}