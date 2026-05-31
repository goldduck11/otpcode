package ru.courseproject.otpcode.auth.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank @Size(min = 3, max = 100)
        String login,
        @NotBlank @Size(min = 6, max = 100)
        String password,
        @NotBlank
        @Pattern(regexp = "ADMIN|USER")
        String role,
        String email,
        String phone,
        String telegramChatId
) {
}
