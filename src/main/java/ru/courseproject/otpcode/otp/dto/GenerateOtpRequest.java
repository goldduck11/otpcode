package ru.courseproject.otpcode.otp.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record GenerateOtpRequest(
        String operationId,
        @NotBlank
        @Pattern(regexp = "SMS|EMAIL|TELEGRAM|FILE")
        String channel
) {
}
