package ru.courseproject.otpcode.otp.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import ru.courseproject.otpcode.notification.email.EmailNotificationService;
import ru.courseproject.otpcode.notification.file.FileNotificationService;
import ru.courseproject.otpcode.notification.sms.SmsNotificationService;
import ru.courseproject.otpcode.notification.telegram.TelegramNotificationService;
import ru.courseproject.otpcode.otp.dto.GenerateOtpRequest;
import ru.courseproject.otpcode.otp.dto.GenerateOtpResponse;
import ru.courseproject.otpcode.otp.dto.ValidateOtpRequest;
import ru.courseproject.otpcode.otp.dto.ValidateOtpResponse;
import ru.courseproject.otpcode.otp.enums.DeliveryChannel;
import ru.courseproject.otpcode.otp.enums.OtpStatus;
import ru.courseproject.otpcode.otp.model.OtpCode;
import ru.courseproject.otpcode.otp.model.OtpConfig;
import ru.courseproject.otpcode.otp.repository.OtpCodeRepository;
import ru.courseproject.otpcode.user.model.User;
import ru.courseproject.otpcode.user.repository.UserRepository;

import java.security.SecureRandom;
import java.time.LocalDateTime;

import static org.springframework.http.HttpStatus.BAD_REQUEST;
import static org.springframework.http.HttpStatus.NOT_FOUND;

@Service
public class OtpService {

    private final UserRepository userRepository;
    private final OtpConfigService otpConfigService;
    private final OtpCodeRepository otpCodeRepository;
    private final EmailNotificationService emailNotificationService;
    private final SmsNotificationService smsNotificationService;
    private final TelegramNotificationService telegramNotificationService;
    private final FileNotificationService fileNotificationService;
    private final SecureRandom random = new SecureRandom();

    public OtpService(UserRepository userRepository,
                      OtpConfigService otpConfigService,
                      OtpCodeRepository otpCodeRepository,
                      EmailNotificationService emailNotificationService,
                      SmsNotificationService smsNotificationService,
                      TelegramNotificationService telegramNotificationService,
                      FileNotificationService fileNotificationService) {
        this.userRepository = userRepository;
        this.otpConfigService = otpConfigService;
        this.otpCodeRepository = otpCodeRepository;
        this.emailNotificationService = emailNotificationService;
        this.smsNotificationService = smsNotificationService;
        this.telegramNotificationService = telegramNotificationService;
        this.fileNotificationService = fileNotificationService;
    }

    @Transactional
    public GenerateOtpResponse generate(String login, GenerateOtpRequest request) {
        User user = userRepository.findByLogin(login)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Пользователь не найден"));
        OtpConfig config = otpConfigService.getCurrentConfig();
        DeliveryChannel channel = parseChannel(request.channel());

        String code = generateNumericCode(config.getCodeLength());
        LocalDateTime expiresAt = LocalDateTime.now().plusSeconds(config.getExpirySeconds());

        otpCodeRepository.expireActiveForOperation(user.getId(), request.operationId());

        OtpCode otpCode = new OtpCode();
        otpCode.setUserId(user.getId());
        otpCode.setOperationId(request.operationId());
        otpCode.setCode(code);
        otpCode.setStatus(OtpStatus.ACTIVE);
        otpCode.setExpiresAt(expiresAt);
        otpCodeRepository.save(otpCode);

        dispatch(user, request.operationId(), code, channel);

        return new GenerateOtpResponse(request.operationId(), channel.name(), expiresAt, "ACTIVE");
    }

    @Transactional
    public ValidateOtpResponse validate(String login, ValidateOtpRequest request) {
        User user = userRepository.findByLogin(login)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Пользователь не найден"));
        OtpCode otpCode = otpCodeRepository.findActiveCode(user.getId(), request.operationId(), request.code()).orElse(null);
        if (otpCode == null) {
            return new ValidateOtpResponse(false, "NOT_FOUND_OR_ALREADY_USED");
        }
        if (otpCode.getExpiresAt().isBefore(LocalDateTime.now()) || otpCode.getExpiresAt().isEqual(LocalDateTime.now())) {
            otpCodeRepository.markExpired(otpCode.getId());
            return new ValidateOtpResponse(false, "EXPIRED");
        }

        otpCodeRepository.markUsed(otpCode.getId(), LocalDateTime.now());
        return new ValidateOtpResponse(true, "USED");
    }

    @Transactional
    public int expireOutdatedCodes() {
        return otpCodeRepository.expireAllPastDue(LocalDateTime.now());
    }

    private void dispatch(User user, String operationId, String code, DeliveryChannel channel) {
        switch (channel) {
            case SMS -> smsNotificationService.sendCode(user, code, operationId);
            case EMAIL -> emailNotificationService.sendCode(user, code, operationId);
            case TELEGRAM -> telegramNotificationService.sendCode(user, code, operationId);
            case FILE -> fileNotificationService.saveCode(user, code, operationId);
        }
    }

    private DeliveryChannel parseChannel(String channel) {
        try {
            return DeliveryChannel.valueOf(channel);
        } catch (IllegalArgumentException ex) {
            throw new ResponseStatusException(BAD_REQUEST, "Допустимые каналы: SMS, EMAIL, TELEGRAM, FILE");
        }
    }

    private String generateNumericCode(int length) {
        StringBuilder builder = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            builder.append(random.nextInt(10));
        }
        return builder.toString();
    }
}
