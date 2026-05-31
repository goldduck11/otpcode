package ru.courseproject.otpcode.notification.email;

import jakarta.mail.Authenticator;
import jakarta.mail.Message;
import jakarta.mail.MessagingException;
import jakarta.mail.PasswordAuthentication;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import ru.courseproject.otpcode.user.model.User;

import java.io.InputStream;
import java.util.Properties;

@Service
public class EmailNotificationService {

    private static final Logger log = LoggerFactory.getLogger(EmailNotificationService.class);

    private final String username;
    private final String password;
    private final String fromEmail;
    private final Session session;
    private final boolean emulate;

    public EmailNotificationService(@Value("${otp.notification.email.emulate:true}") boolean emulate) {
        this.emulate = emulate;

        Properties config = loadConfig();
        this.username = config.getProperty("email.username");
        this.password = config.getProperty("email.password");
        this.fromEmail = config.getProperty("email.from");

        this.session = Session.getInstance(config, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(username, password);
            }
        });
    }

    private Properties loadConfig() {
        try (InputStream inputStream = EmailNotificationService.class.getClassLoader().getResourceAsStream("email.properties")) {
            if (inputStream == null) {
                throw new IllegalStateException("email.properties not found in classpath");
            }
            Properties props = new Properties();
            props.load(inputStream);
            return props;
        } catch (Exception e) {
            throw new RuntimeException("Failed to load email configuration", e);
        }
    }

    public void sendCode(User user, String code, String operationId) {
        if (user.getEmail() == null || user.getEmail().isBlank()) {
            throw new IllegalArgumentException("У пользователя не указан email");
        }

        if (emulate) {
            log.info("[EMAIL-EMULATOR] to={}, code={}, operation={}", user.getEmail(), code, operationId);
            return;
        }

        try {
            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(fromEmail));
            message.setRecipient(Message.RecipientType.TO, new InternetAddress(user.getEmail()));
            message.setSubject("Your OTP Code");
            message.setText("Your verification code is: " + code + (operationId == null ? "" : "\nOperation: " + operationId));
            Transport.send(message);
            log.info("Email with OTP sent to {}", user.getEmail());
        } catch (MessagingException e) {
            throw new RuntimeException("Failed to send email", e);
        }
    }
}
