package com.filemanadger.controller.request;

import com.filemanadger.enums.PermissionEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.UUID;

@Schema(description = "Запрос объекта расшаривания файла")
public record ShareRequest(
        @NotNull(message = "fileId обязателен")
        @Schema(description = "ID файла", example = "3fa85f64-5717-4562-b3fc-2c963f66afa6")
        UUID fileId,

        @NotBlank(message = "sharedWithEmail обязателен")
        @Schema(description = "Email получателя шаринга", example = "friend@example.com")
        String sharedWithEmail,

        @NotNull(message = "permission обязателен")
        @Schema(description = "Права доступа", example = "VIEW")
        PermissionEnum permission,

        @NotBlank(message = "token обязателен")
        @Schema(description = "Токен шаринга", example = "b5a1c2...")
        String token,

        @Schema(description = "Дата истечения доступа")
        LocalDateTime expiresAt
) {
}

