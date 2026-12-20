package com.filemanadger.config;

import com.filemanadger.entity.User;
import com.filemanadger.enums.Role;
import com.filemanadger.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Создание учётной записи администратора и поддержка access_level для ГОСТ (лаб. №6).
 * Отключите app.admin.seed=false в production.
 */
@Slf4j
@Component
@Order(100)
@RequiredArgsConstructor
public class AdminUserBootstrap implements ApplicationRunner {

    private static final int ADMIN_ACCESS_LEVEL = 3;

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.admin.seed:true}")
    private boolean seed;

    @Value("${app.admin.username:admin}")
    private String adminUsername;

    @Value("${app.admin.password:}")
    private String adminPassword;

    @Override
    public void run(ApplicationArguments args) {
        if (!seed) {
            return;
        }
        String u = adminUsername != null ? adminUsername.trim() : "";
        if (u.isEmpty()) {
            return;
        }
        userRepository.findByUsername(u).ifPresentOrElse(this::ensureAdminAccess, () -> {
            if (adminPassword == null || adminPassword.isBlank()) {
                log.warn("APP_ADMIN_PASSWORD не задан — администратор {} не будет создан автоматически", u);
                return;
            }
            createAdmin(u);
        });
    }

    private void ensureAdminAccess(User admin) {
        boolean changed = false;
        if (admin.getRole() != Role.ADMIN) {
            admin.setRole(Role.ADMIN);
            changed = true;
        }
        if (admin.getAccessLevel() != ADMIN_ACCESS_LEVEL) {
            admin.setAccessLevel(ADMIN_ACCESS_LEVEL);
            changed = true;
        }
        if (changed) {
            userRepository.save(admin);
            log.info("Обновлён пользователь {}: role={}, accessLevel={}", admin.getUsername(), admin.getRole(), admin.getAccessLevel());
        }
    }

    private void createAdmin(String username) {
        User admin = User.builder()
                .id(UUID.randomUUID())
                .username(username)
                .email(username + "@users.local")
                .passwordHash(passwordEncoder.encode(adminPassword))
                .role(Role.ADMIN)
                .fullName("Administrator")
                .isActive(true)
                .accessLevel(ADMIN_ACCESS_LEVEL)
                .createdAt(LocalDateTime.now())
                .build();
        userRepository.save(admin);
        log.info("Создан администратор {}", username);
    }
}
