package com.lowcost.service;

import com.lowcost.dto.booking.BookingResponseDto;
import com.lowcost.dto.booking.CreateBookingRequestDto;
import com.lowcost.dto.flight.FlightPricePreviewDto;
import com.lowcost.entity.BookingEntity;
import com.lowcost.entity.FlightEntity;
import com.lowcost.entity.PaymentEntity;
import com.lowcost.entity.PriceHistoryEntity;
import com.lowcost.entity.UserEntity;
import com.lowcost.repository.BookingRepository;
import com.lowcost.repository.FlightRepository;
import com.lowcost.repository.PaymentRepository;
import com.lowcost.repository.PriceHistoryRepository;
import com.lowcost.repository.UserRepository;
import com.lowcost.util.BookingReferenceGenerator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class BookingService {

    private final BookingRepository bookingRepository;
    private final FlightRepository flightRepository;
    private final PaymentRepository paymentRepository;
    private final UserRepository userRepository;
    private final PriceHistoryRepository priceHistoryRepository;
    private final PricingService pricingService;

    public BookingService(BookingRepository bookingRepository,
                          FlightRepository flightRepository,
                          PaymentRepository paymentRepository,
                          UserRepository userRepository,
                          PriceHistoryRepository priceHistoryRepository,
                          PricingService pricingService) {
        this.bookingRepository = bookingRepository;
        this.flightRepository = flightRepository;
        this.paymentRepository = paymentRepository;
        this.userRepository = userRepository;
        this.priceHistoryRepository = priceHistoryRepository;
        this.pricingService = pricingService;
    }

    @Transactional
    public BookingResponseDto createBooking(String currentUserEmail, CreateBookingRequestDto request) {
        UserEntity user = userRepository.findByEmail(currentUserEmail)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        FlightEntity flight = flightRepository.findById(request.getFlightId())
                .orElseThrow(() -> new IllegalArgumentException("Flight not found"));

        validateFlightForBooking(flight);

        FlightPricePreviewDto preview = pricingService.previewTotalPrice(
                flight,
                request.getBaggageCount(),
                request.getHasPriorityBoarding()
        );

        BigDecimal oldPrice = pricingService.calculateCurrentTicketPrice(flight);

        flight.setAvailableSeats(flight.getAvailableSeats() - 1);

        BigDecimal newPrice = pricingService.calculateCurrentTicketPrice(flight);
        flight.setCurrentPrice(newPrice);

        flightRepository.save(flight);

        if (oldPrice.compareTo(newPrice) != 0) {
            PriceHistoryEntity priceHistory = PriceHistoryEntity.builder()
                    .flight(flight)
                    .oldPrice(oldPrice)
                    .newPrice(newPrice)
                    .reason("Automatic repricing after booking")
                    .createdAt(LocalDateTime.now())
                    .build();

            priceHistoryRepository.save(priceHistory);
        }

        BookingEntity booking = BookingEntity.builder()
                .bookingReference(BookingReferenceGenerator.generate())
                .user(user)
                .flight(flight)
                .baggageCount(preview.getBaggageCount())
                .hasPriorityBoarding(preview.getHasPriorityBoarding())
                .ticketPrice(preview.getCurrentTicketPrice())
                .baggagePrice(preview.getBaggagePrice())
                .priorityPrice(preview.getPriorityPrice())
                .totalPrice(preview.getTotalPrice())
                .status("CREATED")
                .createdAt(LocalDateTime.now())
                .build();

        BookingEntity savedBooking = bookingRepository.save(booking);

        PaymentEntity payment = PaymentEntity.builder()
                .booking(savedBooking)
                .amount(savedBooking.getTotalPrice())
                .status("PENDING")
                .paymentMethod("CARD")
                .paidAt(null)
                .createdAt(LocalDateTime.now())
                .build();

        paymentRepository.save(payment);

        return mapToResponseDto(savedBooking);
    }

    public List<BookingResponseDto> getMyBookings(String currentUserEmail) {
        UserEntity user = userRepository.findByEmail(currentUserEmail)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        return bookingRepository.findAllByUser_IdOrderByCreatedAtDesc(user.getId())
                .stream()
                .map(this::mapToResponseDto)
                .toList();
    }

    public BookingResponseDto getBookingById(Long bookingId, String currentUserEmail, boolean isAdmin) {
        BookingEntity booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new IllegalArgumentException("Booking not found"));

        boolean isOwner = booking.getUser().getEmail().equalsIgnoreCase(currentUserEmail);

        if (!isAdmin && !isOwner) {
            throw new IllegalArgumentException("Access denied");
        }

        return mapToResponseDto(booking);
    }

    private void validateFlightForBooking(FlightEntity flight) {
        if (!"SCHEDULED".equals(flight.getStatus())) {
            throw new IllegalArgumentException("Flight is not available for booking");
        }

        if (flight.getDepartureTime() == null || !flight.getDepartureTime().isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException("Flight departure time is invalid");
        }

        if (flight.getAvailableSeats() == null || flight.getAvailableSeats() <= 0) {
            throw new IllegalArgumentException("No available seats");
        }
    }

    private BookingResponseDto mapToResponseDto(BookingEntity booking) {
        return BookingResponseDto.builder()
                .id(booking.getId())
                .bookingReference(booking.getBookingReference())
                .userId(booking.getUser().getId())
                .flightId(booking.getFlight().getId())
                .baggageCount(booking.getBaggageCount())
                .hasPriorityBoarding(booking.getHasPriorityBoarding())
                .ticketPrice(booking.getTicketPrice())
                .baggagePrice(booking.getBaggagePrice())
                .priorityPrice(booking.getPriorityPrice())
                .totalPrice(booking.getTotalPrice())
                .status(booking.getStatus())
                .createdAt(booking.getCreatedAt())
                .build();
    }
}