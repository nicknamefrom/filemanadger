package com.filemanadger.controller;

import com.filemanadger.controller.request.UpdateAccessLevelRequest;
import com.filemanadger.controller.response.AdminUserSummaryResponse;
import com.filemanadger.entity.User;
import com.filemanadger.security.CurrentUserService;
import com.filemanadger.service.AdminUserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/admin/users")
@RequiredArgsConstructor
@Tag(name = "Администрирование", description = "Управление уровнями доступа пользователей")
@SecurityRequirement(name = "bearerAuth")
public class AdminUserController {

    private final AdminUserService adminUserService;
    private final CurrentUserService currentUserService;

    @Operation(summary = "Проверка доступа к панели администратора")
    @GetMapping("/access")
    public ResponseEntity<Void> verifyAccess() {
        currentUserService.requireCurrentUser();
        return ResponseEntity.ok().build();
    }

    @Operation(summary = "Список пользователей с уровнями доступа")
    @GetMapping
    public ResponseEntity<List<AdminUserSummaryResponse>> listUsers() {
        User admin = currentUserService.requireCurrentUser();
        return ResponseEntity.ok(adminUserService.listUsers(admin));
    }

    @Operation(summary = "Изменить уровень доступа пользователя")
    @PutMapping("/{id}/access-level")
    public ResponseEntity<AdminUserSummaryResponse> updateAccessLevel(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateAccessLevelRequest request
    ) {
        User admin = currentUserService.requireCurrentUser();
        return ResponseEntity.ok(adminUserService.updateAccessLevel(id, request, admin));
    }
}
