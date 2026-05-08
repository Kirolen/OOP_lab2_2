package com.lowcost.service;

import com.lowcost.dto.payment.PaymentResponseDto;
import com.lowcost.entity.BookingEntity;
import com.lowcost.entity.PaymentEntity;
import com.lowcost.repository.BookingRepository;
import com.lowcost.repository.PaymentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class PaymentService {

    private final BookingRepository bookingRepository;
    private final PaymentRepository paymentRepository;

    public PaymentService(BookingRepository bookingRepository,
                          PaymentRepository paymentRepository) {
        this.bookingRepository = bookingRepository;
        this.paymentRepository = paymentRepository;
    }

    @Transactional
    public PaymentResponseDto payForBooking(Long bookingId,
                                            String currentUserEmail,
                                            boolean isAdmin,
                                            String paymentMethod) {
        BookingEntity booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new IllegalArgumentException("Booking not found"));

        boolean isOwner = booking.getUser().getEmail().equalsIgnoreCase(currentUserEmail);

        if (!isAdmin && !isOwner) {
            throw new IllegalArgumentException("Access denied");
        }

        if ("PAID".equals(booking.getStatus())) {
            throw new IllegalArgumentException("Booking is already paid");
        }

        if ("CANCELLED".equals(booking.getStatus())) {
            throw new IllegalArgumentException("Cancelled booking cannot be paid");
        }

        PaymentEntity payment = paymentRepository.findByBooking_Id(bookingId)
                .orElseThrow(() -> new IllegalArgumentException("Payment not found"));

        if ("PAID".equals(payment.getStatus())) {
            throw new IllegalArgumentException("Payment is already completed");
        }

        String normalizedPaymentMethod = normalizePaymentMethod(paymentMethod);

        payment.setStatus("PAID");
        payment.setPaymentMethod(normalizedPaymentMethod);
        payment.setPaidAt(LocalDateTime.now());

        booking.setStatus("PAID");

        paymentRepository.save(payment);
        bookingRepository.save(booking);

        return mapToResponseDto(payment);
    }

    private String normalizePaymentMethod(String paymentMethod) {
        if (paymentMethod == null || paymentMethod.isBlank()) {
            return "CARD";
        }

        String normalized = paymentMethod.trim().toUpperCase();

        return switch (normalized) {
            case "CARD", "CASH", "TRANSFER" -> normalized;
            default -> throw new IllegalArgumentException("Unsupported payment method");
        };
    }

    private PaymentResponseDto mapToResponseDto(PaymentEntity payment) {
        return PaymentResponseDto.builder()
                .id(payment.getId())
                .bookingId(payment.getBooking().getId())
                .amount(payment.getAmount())
                .status(payment.getStatus())
                .paymentMethod(payment.getPaymentMethod())
                .paidAt(payment.getPaidAt())
                .createdAt(payment.getCreatedAt())
                .build();
    }
}