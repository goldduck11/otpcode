package ru.courseproject.otpcode.otp.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import ru.courseproject.otpcode.otp.model.OtpConfig;
import ru.courseproject.otpcode.otp.repository.OtpConfigRepository;

@Service
public class OtpConfigService {

    private final OtpConfigRepository otpConfigRepository;
    private final int defaultCodeLength;
    private final int defaultExpirySeconds;

    public OtpConfigService(OtpConfigRepository otpConfigRepository,
                            @Value("${otp.config.default-code-length:6}") int defaultCodeLength,
                            @Value("${otp.config.default-expiry-seconds:120}") int defaultExpirySeconds) {
        this.otpConfigRepository = otpConfigRepository;
        this.defaultCodeLength = defaultCodeLength;
        this.defaultExpirySeconds = defaultExpirySeconds;
    }

    public OtpConfig getCurrentConfig() {
        return otpConfigRepository.findById(Boolean.TRUE).orElseGet(() -> {
            OtpConfig config = new OtpConfig(Boolean.TRUE, defaultCodeLength, defaultExpirySeconds);
            return otpConfigRepository.save(config);
        });
    }

    public OtpConfig updateConfig(int codeLength, int expirySeconds) {
        OtpConfig config = new OtpConfig(Boolean.TRUE, codeLength, expirySeconds);
        return otpConfigRepository.save(config);
    }
}
