package com.filemanadger.security;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Учёт неудачных попыток входа и временная блокировка (лаб. №7).
 */
@Slf4j
@Service
public class LoginAttemptService {

    public static final String MSG_TOO_MANY_ATTEMPTS = "Too many login attempts. Please try again later.";
    public static final String MSG_ACCOUNT_BLOCKED = "Account temporarily blocked due to multiple failed login attempts";

    private final Map<String, Integer> attemptsByUser = new ConcurrentHashMap<>();
    private final Map<String, LocalDateTime> blockedUntilByUser = new ConcurrentHashMap<>();

    private final int maxAttempts;
    private final int blockMinutes;

    public LoginAttemptService(
            @Value("${app.security.login-max-attempts:5}") int maxAttempts,
            @Value("${app.security.login-block-minutes:5}") int blockMinutes
    ) {
        this.maxAttempts = maxAttempts;
        this.blockMinutes = blockMinutes;
    }

    public boolean isBlocked(String username) {
        if (username == null || username.isBlank()) {
            return false;
        }
        String key = normalize(username);
        LocalDateTime until = blockedUntilByUser.get(key);
        if (until == null) {
            return false;
        }
        if (until.isAfter(LocalDateTime.now())) {
            return true;
        }
        blockedUntilByUser.remove(key);
        attemptsByUser.remove(key);
        return false;
    }

    public void loginFailed(String username) {
        if (username == null || username.isBlank()) {
            return;
        }
        String key = normalize(username);
        synchronized (lockFor(key)) {
            int count = attemptsByUser.getOrDefault(key, 0) + 1;
            attemptsByUser.put(key, count);
            if (count > 1) {
                log.warn("Multiple failed login attempts for user: {}", username);
            }
            if (count >= maxAttempts) {
                blockedUntilByUser.put(key, LocalDateTime.now().plusMinutes(blockMinutes));
                log.warn("User {} blocked due to multiple failed login attempts", username);
            }
        }
    }

    public void loginSucceeded(String username) {
        if (username == null || username.isBlank()) {
            return;
        }
        String key = normalize(username);
        synchronized (lockFor(key)) {
            attemptsByUser.remove(key);
            blockedUntilByUser.remove(key);
        }
    }

    private static String normalize(String username) {
        return username.trim().toLowerCase(Locale.ROOT);
    }

    private static final Map<String, Object> locks = new ConcurrentHashMap<>();

    private static Object lockFor(String normalizedKey) {
        return locks.computeIfAbsent(normalizedKey, k -> new Object());
    }
}
