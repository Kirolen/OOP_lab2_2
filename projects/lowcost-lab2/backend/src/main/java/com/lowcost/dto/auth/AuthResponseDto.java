package com.lowcost.dto.auth;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class AuthResponseDto {
    private Long id;
    private String email;
    private String fullName;
    private String role;
    private String token;
}