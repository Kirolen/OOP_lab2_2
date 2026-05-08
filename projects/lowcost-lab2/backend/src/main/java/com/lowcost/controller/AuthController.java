package com.lowcost.controller;

import com.lowcost.dto.auth.AuthResponseDto;
import com.lowcost.dto.auth.LoginRequestDto;
import com.lowcost.dto.auth.RegisterRequestDto;
import com.lowcost.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public AuthResponseDto register(@Valid @RequestBody RegisterRequestDto request) {
        return authService.register(request);
    }

    @PostMapping("/login")
    public AuthResponseDto login(@Valid @RequestBody LoginRequestDto request) {
        return authService.login(request);
    }

    @GetMapping("/me")
    public AuthResponseDto me(Authentication authentication) {
        return authService.getCurrentUser(authentication.getName());
    }
}