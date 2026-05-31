package ru.courseproject.otpcode.admin.controller;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.courseproject.otpcode.admin.dto.UpdateOtpConfigRequest;
import ru.courseproject.otpcode.admin.dto.UserResponse;
import ru.courseproject.otpcode.admin.service.AdminService;
import ru.courseproject.otpcode.otp.model.OtpConfig;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @GetMapping("/otp-config")
    public ResponseEntity<OtpConfig> getOtpConfig() {
        return ResponseEntity.ok(adminService.getOtpConfig());
    }

    @PutMapping("/otp-config")
    public ResponseEntity<OtpConfig> updateOtpConfig(@RequestBody @Valid UpdateOtpConfigRequest request) {
        return ResponseEntity.ok(adminService.updateOtpConfig(request.codeLength(), request.expirySeconds()));
    }

    @GetMapping("/users")
    public ResponseEntity<List<UserResponse>> getUsers() {
        return ResponseEntity.ok(adminService.getUsersWithoutAdmins());
    }

    @DeleteMapping("/users/{id}")
    public ResponseEntity<Map<String, String>> deleteUser(@PathVariable Long id) {
        adminService.deleteUser(id);
        return ResponseEntity.ok(Map.of("message", "Пользователь удален"));
    }
}
