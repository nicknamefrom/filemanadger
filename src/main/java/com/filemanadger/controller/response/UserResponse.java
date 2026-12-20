package com.filemanadger.controller.response;

import com.filemanadger.enums.Role;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;
import java.util.UUID;

@Schema(description = "Объект ответа пользователя")
public record UserResponse(
        @Schema(description = "Уникальный идентификатор пользователя", example = "3fa85f64-5717-4562-b3fc-2c963f66afa6")
        UUID id,

        @Schema(description = "Имя пользователя (логин)", example = "student1")
        String username,

        @Schema(description = "Email пользователя", example = "john@example.com")
        String email,

        @Schema(description = "Роль в системе (USER / ADMIN)")
        Role role,

        @Schema(description = "Полное имя пользователя")
        String fullName,

        @Schema(description = "Активность пользователя", example = "true")
        boolean isActive,

        @Schema(description = "Дата создания")
        LocalDateTime createdAt
) {
}

