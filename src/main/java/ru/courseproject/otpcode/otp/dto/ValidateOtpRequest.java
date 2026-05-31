package ru.courseproject.otpcode.otp.dto;

import jakarta.validation.constraints.NotBlank;

public record ValidateOtpRequest(
        String operationId,
        @NotBlank String code
) {
}
