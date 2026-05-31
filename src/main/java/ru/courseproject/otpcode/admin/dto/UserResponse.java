package ru.courseproject.otpcode.admin.dto;

public record UserResponse(
        Long id,
        String login,
        String email,
        String phone,
        String telegramChatId
) {
}
