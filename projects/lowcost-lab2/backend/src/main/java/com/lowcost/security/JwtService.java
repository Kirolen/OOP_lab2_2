package com.lowcost.security;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.interfaces.DecodedJWT;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Date;

@Service
public class JwtService {

    @Value("${app.jwt.secret}")
    private String secret;

    @Value("${app.jwt.expiration}")
    private long expirationMillis;

    private Algorithm algorithm;

    @PostConstruct
    public void init() {
        this.algorithm = Algorithm.HMAC256(secret);
    }

    public String generateToken(Long userId, String email, String role) {
        long now = System.currentTimeMillis();

        return JWT.create()
                .withSubject(email)
                .withClaim("userId", userId)
                .withClaim("email", email)
                .withClaim("role", role)
                .withIssuedAt(new Date(now))
                .withExpiresAt(new Date(now + expirationMillis))
                .sign(algorithm);
    }

    public DecodedJWT validateToken(String token) {
        return JWT.require(algorithm)
                .build()
                .verify(token);
    }

    public String extractEmail(String token) {
        return validateToken(token).getClaim("email").asString();
    }

    public String extractRole(String token) {
        return validateToken(token).getClaim("role").asString();
    }

    public Long extractUserId(String token) {
        return validateToken(token).getClaim("userId").asLong();
    }
}