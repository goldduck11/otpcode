package ru.courseproject.otpcode.otp.controller;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.courseproject.otpcode.otp.dto.GenerateOtpRequest;
import ru.courseproject.otpcode.otp.dto.GenerateOtpResponse;
import ru.courseproject.otpcode.otp.dto.ValidateOtpRequest;
import ru.courseproject.otpcode.otp.dto.ValidateOtpResponse;
import ru.courseproject.otpcode.otp.service.OtpService;

@RestController
@RequestMapping("/api/user/otp")
@PreAuthorize("hasAnyRole('USER','ADMIN')")
public class UserOtpController {

    private final OtpService otpService;

    public UserOtpController(OtpService otpService) {
        this.otpService = otpService;
    }

    @PostMapping("/generate")
    public ResponseEntity<GenerateOtpResponse> generateOtp(@RequestBody @Valid GenerateOtpRequest request,
                                                           Authentication authentication) {
        return ResponseEntity.ok(otpService.generate(authentication.getName(), request));
    }

    @PostMapping("/validate")
    public ResponseEntity<ValidateOtpResponse> validateOtp(@RequestBody @Valid ValidateOtpRequest request,
                                                           Authentication authentication) {
        return ResponseEntity.ok(otpService.validate(authentication.getName(), request));
    }
}
