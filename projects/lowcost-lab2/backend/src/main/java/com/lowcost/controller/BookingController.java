package com.lowcost.controller;

import com.lowcost.dto.booking.BookingResponseDto;
import com.lowcost.dto.booking.CreateBookingRequestDto;
import com.lowcost.service.BookingService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {

    private final BookingService bookingService;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @PostMapping
    public BookingResponseDto createBooking(@Valid @RequestBody CreateBookingRequestDto request,
                                            Authentication authentication) {
        return bookingService.createBooking(authentication.getName(), request);
    }

    @GetMapping("/my")
    public List<BookingResponseDto> getMyBookings(Authentication authentication) {
        return bookingService.getMyBookings(authentication.getName());
    }

    @GetMapping("/{id}")
    public BookingResponseDto getBookingById(@PathVariable Long id, Authentication authentication) {
        boolean isAdmin = authentication.getAuthorities()
                .stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch("ROLE_ADMIN"::equals);

        return bookingService.getBookingById(id, authentication.getName(), isAdmin);
    }
}