package com.lowcost.controller;

import com.lowcost.dto.payment.PaymentResponseDto;
import com.lowcost.service.PaymentService;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/bookings")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping("/{id}/pay")
    public PaymentResponseDto payForBooking(@PathVariable Long id,
                                            @RequestParam(defaultValue = "CARD") String paymentMethod,
                                            Authentication authentication) {
        boolean isAdmin = authentication.getAuthorities()
                .stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch("ROLE_ADMIN"::equals);

        return paymentService.payForBooking(id, authentication.getName(), isAdmin, paymentMethod);
    }
}