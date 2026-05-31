package ru.courseproject.otpcode.notification.file;

import org.springframework.stereotype.Service;
import ru.courseproject.otpcode.user.model.User;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;

@Service
public class FileNotificationService {

    private static final Path OUTPUT = Path.of("otp-codes.txt");

    public void saveCode(User user, String code, String operationId) {
        String line = String.format(
                "%s | user=%s | operation=%s | code=%s%n",
                LocalDateTime.now(),
                user.getLogin(),
                operationId == null ? "-" : operationId,
                code
        );
        try {
            Files.writeString(
                    OUTPUT,
                    line,
                    StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.WRITE,
                    StandardOpenOption.APPEND
            );
        } catch (IOException ex) {
            throw new IllegalStateException("Не удалось записать OTP код в файл", ex);
        }
    }
}
