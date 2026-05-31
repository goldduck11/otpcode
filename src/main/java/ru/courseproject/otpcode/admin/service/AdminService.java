package ru.courseproject.otpcode.admin.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import ru.courseproject.otpcode.admin.dto.UserResponse;
import ru.courseproject.otpcode.otp.model.OtpConfig;
import ru.courseproject.otpcode.otp.service.OtpConfigService;
import ru.courseproject.otpcode.user.model.User;
import ru.courseproject.otpcode.user.repository.UserRepository;

import java.util.List;

import static org.springframework.http.HttpStatus.NOT_FOUND;

@Service
public class AdminService {

    private final UserRepository userRepository;
    private final OtpConfigService otpConfigService;

    public AdminService(UserRepository userRepository, OtpConfigService otpConfigService) {
        this.userRepository = userRepository;
        this.otpConfigService = otpConfigService;
    }

    public OtpConfig getOtpConfig() {
        return otpConfigService.getCurrentConfig();
    }

    public OtpConfig updateOtpConfig(int codeLength, int expirySeconds) {
        return otpConfigService.updateConfig(codeLength, expirySeconds);
    }

    public List<UserResponse> getUsersWithoutAdmins() {
        return userRepository.findAllNonAdmins().stream().map(this::mapUser).toList();
    }

    @Transactional
    public void deleteUser(Long id) {
        int updated = userRepository.deleteByIdReturningCount(id);
        if (updated == 0) {
            throw new ResponseStatusException(NOT_FOUND, "Пользователь не найден");
        }
    }

    private UserResponse mapUser(User user) {
        return new UserResponse(
                user.getId(),
                user.getLogin(),
                user.getEmail(),
                user.getPhone(),
                user.getTelegramChatId()
        );
    }
}
