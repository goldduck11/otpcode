package ru.courseproject.otpcode.otp.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class OtpExpirationScheduler {

    private static final Logger log = LoggerFactory.getLogger(OtpExpirationScheduler.class);

    private final OtpService otpService;

    public OtpExpirationScheduler(OtpService otpService) {
        this.otpService = otpService;
    }

    @Scheduled(fixedDelayString = "${otp.scheduler.expire-interval-ms:30000}")
    public void expireCodes() {
        int expired = otpService.expireOutdatedCodes();
        if (expired > 0) {
            log.info("Expired OTP codes: {}", expired);
        }
    }
}
