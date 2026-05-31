package ru.courseproject.otpcode.auth.dto;

public record AuthResponse(String token, long expiresInSeconds) {
}
