package com.filemanadger.service.impl;

import com.filemanadger.controller.request.UpdateAccessLevelRequest;
import com.filemanadger.controller.response.AdminUserSummaryResponse;
import com.filemanadger.entity.User;
import com.filemanadger.enums.Role;
import com.filemanadger.exception.ForbiddenOperationException;
import com.filemanadger.repository.UserRepository;
import com.filemanadger.security.AccessLevels;
import com.filemanadger.service.AdminUserService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AdminUserServiceImpl implements AdminUserService {

    private final UserRepository userRepository;

    @Override
    @Transactional(readOnly = true)
    public List<AdminUserSummaryResponse> listUsers(User admin) {
        requireAdmin(admin);
        return userRepository.findAllByOrderByUsernameAsc().stream()
                .map(this::toSummary)
                .toList();
    }

    @Override
    @Transactional
    public AdminUserSummaryResponse updateAccessLevel(UUID userId, UpdateAccessLevelRequest request, User admin) {
        requireAdmin(admin);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("Пользователь не найден"));
        if (user.getRole() == Role.ADMIN) {
            throw new IllegalArgumentException("Учётную запись администратора нельзя изменять");
        }
        if (request.accessLevel() > AccessLevels.GOST) {
            throw new IllegalArgumentException("Можно назначить только уровень 1 (обычный) или 2 (ГОСТ)");
        }
        AccessLevels.requireValid(request.accessLevel());
        user.setAccessLevel(request.accessLevel());
        return toSummary(userRepository.save(user));
    }

    private void requireAdmin(User user) {
        if (user.getRole() == Role.ADMIN) {
            return;
        }
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch("ROLE_ADMIN"::equals)) {
            return;
        }
        throw new ForbiddenOperationException("Страница доступна только администратору (роль ADMIN)");
    }

    private AdminUserSummaryResponse toSummary(User user) {
        return new AdminUserSummaryResponse(
                user.getId(),
                user.getUsername(),
                user.getRole(),
                user.getAccessLevel()
        );
    }
}
