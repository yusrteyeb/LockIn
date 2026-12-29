package com.lockin.api.auth.dto;

public record AuthResponse(String token, UserDto user) {
}
