package ru.courseproject.otpcode.auth.service;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import ru.courseproject.otpcode.auth.dto.AuthResponse;
import ru.courseproject.otpcode.auth.dto.LoginRequest;
import ru.courseproject.otpcode.auth.dto.RegisterRequest;
import ru.courseproject.otpcode.user.model.User;
import ru.courseproject.otpcode.user.model.UserRole;
import ru.courseproject.otpcode.user.repository.UserRepository;

import static org.springframework.http.HttpStatus.BAD_REQUEST;
import static org.springframework.http.HttpStatus.CONFLICT;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       AuthenticationManager authenticationManager,
                       JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    @Transactional
    public void register(RegisterRequest request) {
        UserRole role = parseRole(request.role());
        if (userRepository.existsByLogin(request.login())) {
            throw new ResponseStatusException(CONFLICT, "Пользователь с таким логином уже существует");
        }
        if (role == UserRole.ADMIN && userRepository.existsAdmin()) {
            throw new ResponseStatusException(BAD_REQUEST, "Администратор уже существует");
        }

        User user = new User();
        user.setLogin(request.login());
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setRole(role);
        user.setEmail(request.email());
        user.setPhone(request.phone());
        user.setTelegramChatId(request.telegramChatId());
        userRepository.save(user);
    }

    public AuthResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.login(), request.password())
        );
        String token = jwtService.generateToken(authentication);
        return new AuthResponse(token, jwtService.getExpirationSeconds());
    }

    private UserRole parseRole(String role) {
        try {
            return UserRole.valueOf(role);
        } catch (IllegalArgumentException ex) {
            throw new ResponseStatusException(BAD_REQUEST, "Допустимые роли: ADMIN, USER");
        }
    }
}
