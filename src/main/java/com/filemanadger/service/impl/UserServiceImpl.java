package com.filemanadger.service.impl;

import com.filemanadger.controller.request.UserRequest;
import com.filemanadger.controller.response.UserResponse;
import com.filemanadger.entity.User;
import com.filemanadger.enums.Role;
import com.filemanadger.repository.UserRepository;
import com.filemanadger.service.UserService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@RequiredArgsConstructor
@Service
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;

    @Override
    public List<UserResponse> getAllUsers() {
        return userRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    public UserResponse getUserById(UUID userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("Пользователь с id " + userId + " не найден"));
        return toResponse(user);
    }

    @Override
    public UserResponse addUser(UserRequest request) {
        LocalDateTime now = LocalDateTime.now();
        String username = allocateUsernameFromEmail(request.email(), null);
        User user = User.builder()
                .id(UUID.randomUUID())
                .username(username)
                .email(request.email())
                .passwordHash(request.passwordHash())
                .role(Role.USER)
                .fullName(request.fullName())
                .isActive(Boolean.TRUE.equals(request.isActive()))
                .accessLevel(1)
                .createdAt(now)
                .build();

        User saved = userRepository.save(user);
        return toResponse(saved);
    }

    @Override
    public UserResponse updateUser(UUID userId, UserRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("Пользователь с id " + userId + " не найден"));

        user.setEmail(request.email());
        user.setUsername(allocateUsernameFromEmail(request.email(), userId));
        user.setPasswordHash(request.passwordHash());
        user.setFullName(request.fullName());
        // роль не меняется через этот CRUD (лаб. №6 — отдельная политика)
        user.setActive(Boolean.TRUE.equals(request.isActive()));

        User updated = userRepository.save(user);
        return toResponse(updated);
    }

    @Override
    public void deleteUserById(UUID userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("Пользователь с id " + userId + " не найден"));
        userRepository.delete(user);
    }

    private UserResponse toResponse(User user) {
        return new UserResponse(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getRole(),
                user.getFullName(),
                user.isActive(),
                user.getCreatedAt()
        );
    }

    /**
     * Уникальное имя пользователя из email (локальная часть + суффикс при коллизии).
     *
     * @param excludeUserId при обновлении — игнорировать эту запись при проверке уникальности
     */
    private String allocateUsernameFromEmail(String email, UUID excludeUserId) {
        int at = email.indexOf('@');
        String base = at > 0 ? email.substring(0, at) : email;
        base = base.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9._-]", "_");
        if (base.isBlank()) {
            base = "user";
        }
        String candidate = base;
        int n = 1;
        while (isUsernameTaken(candidate, excludeUserId)) {
            candidate = base + n++;
        }
        return candidate;
    }

    private boolean isUsernameTaken(String candidate, UUID excludeUserId) {
        if (excludeUserId == null) {
            return userRepository.existsByUsername(candidate);
        }
        return userRepository.existsByUsernameAndIdNot(candidate, excludeUserId);
    }
}

