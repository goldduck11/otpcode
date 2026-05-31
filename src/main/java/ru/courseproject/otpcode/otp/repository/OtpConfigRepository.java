package ru.courseproject.otpcode.otp.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.courseproject.otpcode.otp.model.OtpConfig;

public interface OtpConfigRepository extends JpaRepository<OtpConfig, Boolean> {
}
