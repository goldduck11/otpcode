package ru.courseproject.otpcode.admin.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

public record UpdateOtpConfigRequest(
        @Min(4) @Max(10) int codeLength,
        @Min(30) @Max(1800) int expirySeconds
) {
}
