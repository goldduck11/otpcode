package ru.courseproject.otpcode.notification.telegram;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import ru.courseproject.otpcode.user.model.User;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;

@Service
public class TelegramNotificationService {

    private static final Logger logger = LoggerFactory.getLogger(TelegramNotificationService.class);

    private final boolean enabled;
    private final String telegramApiUrl;

    public TelegramNotificationService(@Value("${otp.notification.telegram.enabled:false}") boolean enabled,
                                       @Value("${otp.notification.telegram.bot-token:}") String botToken) {
        this.enabled = enabled;
        this.telegramApiUrl = "https://api.telegram.org/bot" + botToken + "/sendMessage";
    }

    public void sendCode(User user, String code, String operationId) {
        if (user.getTelegramChatId() == null || user.getTelegramChatId().isBlank()) {
            throw new IllegalArgumentException("У пользователя не указан telegramChatId");
        }

        String message = String.format(
                "%s, your confirmation code is: %s%s",
                user.getLogin(),
                code,
                operationId == null ? "" : " (operation: " + operationId + ")"
        );

        if (!enabled || telegramApiUrl.contains("/bot/sendMessage")) {
            logger.info("[TELEGRAM-EMULATOR] chatId={}, text={}", user.getTelegramChatId(), message);
            return;
        }

        String url = String.format(
                "%s?chat_id=%s&text=%s",
                telegramApiUrl,
                user.getTelegramChatId(),
                urlEncode(message)
        );
        sendTelegramRequest(url);
    }

    private void sendTelegramRequest(String url) {
        HttpClient httpClient = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .GET()
                .build();
        try {
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            int statusCode = response.statusCode();
            if (statusCode != 200) {
                logger.error("Telegram API error. Status code: {}", statusCode);
            } else {
                logger.info("Telegram message sent successfully");
            }
        } catch (InterruptedException e) {
            logger.error("Error sending Telegram message: {}", e.getMessage(), e);
            Thread.currentThread().interrupt();
        } catch (IOException e) {
            logger.error("Error sending Telegram message: {}", e.getMessage(), e);
        }
    }

    private static String urlEncode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }
}
