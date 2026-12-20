package com.filemanadger.service.impl;

import com.filemanadger.controller.request.LoginRequest;
import com.filemanadger.controller.request.RegisterRequest;
import com.filemanadger.controller.response.LoginResponse;
import com.filemanadger.entity.User;
import com.filemanadger.enums.Role;
import com.filemanadger.exception.UsernameAlreadyExistsException;
import com.filemanadger.repository.UserRepository;
import com.filemanadger.security.AccessLevels;
import com.filemanadger.security.JwtService;
import com.filemanadger.security.PasswordPolicy;
import com.filemanadger.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private static final String SYNTHETIC_EMAIL_DOMAIN = "@users.local";

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @Value("${app.admin.username:admin}")
    private String adminUsername;

    @Override
    @Transactional
    public void register(RegisterRequest request) {
        String username = request.username().trim();
        if (userRepository.existsByUsername(username)) {
            throw new UsernameAlreadyExistsException();
        }
        PasswordPolicy.requireStrongPassword(request.password());

        String email = username + SYNTHETIC_EMAIL_DOMAIN;
        LocalDateTime now = LocalDateTime.now();
        User user = User.builder()
                .id(UUID.randomUUID())
                .username(username)
                .email(email)
                .passwordHash(passwordEncoder.encode(request.password()))
                .role(Role.USER)
                .fullName(null)
                .isActive(true)
                .accessLevel(1)
                .createdAt(now)
                .build();
        userRepository.save(user);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<LoginResponse> refresh(String refreshToken) {
        if (!jwtService.isTokenValid(refreshToken) || !jwtService.isRefreshToken(refreshToken)) {
            return Optional.empty();
        }
        String username = jwtService.extractUsername(refreshToken);
        return userRepository.findByUsername(username)
                .map(this::syncAdminAccount)
                .map(u -> new LoginResponse(
                        "Токен обновлён",
                        jwtService.generateAccessToken(u.getUsername(), u.getRole(), u.getAccessLevel()),
                        jwtService.generateRefreshToken(u.getUsername(), u.getRole(), u.getAccessLevel())
                ));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<LoginResponse> login(LoginRequest request) {
        String username = request.username().trim();
        return userRepository.findByUsername(username)
                .filter(u -> passwordEncoder.matches(request.password(), u.getPasswordHash()))
                .map(this::syncAdminAccount)
                .map(u -> new LoginResponse(
                        "Аутентификация выполнена успешно",
                        jwtService.generateAccessToken(u.getUsername(), u.getRole(), u.getAccessLevel()),
                        jwtService.generateRefreshToken(u.getUsername(), u.getRole(), u.getAccessLevel())
                ));
    }

    /** Учётка admin всегда с role=ADMIN и access_level=3 в БД и в JWT */
    private User syncAdminAccount(User user) {
        String configuredAdmin = adminUsername != null ? adminUsername.trim() : "";
        if (configuredAdmin.isEmpty() || !configuredAdmin.equalsIgnoreCase(user.getUsername())) {
            return user;
        }
        boolean changed = false;
        if (user.getRole() != Role.ADMIN) {
            user.setRole(Role.ADMIN);
            changed = true;
        }
        if (user.getAccessLevel() != AccessLevels.ADMIN) {
            user.setAccessLevel(AccessLevels.ADMIN);
            changed = true;
        }
        return changed ? userRepository.save(user) : user;
    }
}
