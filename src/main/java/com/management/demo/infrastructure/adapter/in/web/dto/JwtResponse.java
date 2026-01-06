package com.management.demo.infrastructure.adapter.in.web.dto;

public record JwtResponse(
    String token,
    String type,
    String username
) {
    public JwtResponse(String token, String username) {
        this(token, "Bearer", username);
    }
}
