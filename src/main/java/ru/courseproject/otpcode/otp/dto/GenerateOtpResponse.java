package ru.courseproject.otpcode.otp.dto;

import java.time.LocalDateTime;

public record GenerateOtpResponse(
        String operationId,
        String channel,
        LocalDateTime expiresAt,
        String status
) {
}
