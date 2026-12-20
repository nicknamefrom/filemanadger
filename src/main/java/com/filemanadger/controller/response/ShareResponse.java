package com.filemanadger.controller.response;

import com.filemanadger.enums.PermissionEnum;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;
import java.util.UUID;

@Schema(description = "Объект ответа расшаривания файла")
public record ShareResponse(
        @Schema(description = "Уникальный идентификатор шаринга", example = "3fa85f64-5717-4562-b3fc-2c963f66afa6")
        UUID id,

        @Schema(description = "ID файла", example = "3fa85f64-5717-4562-b3fc-2c963f66afa6")
        UUID fileId,

        @Schema(description = "Email получателя", example = "friend@example.com")
        String sharedWithEmail,

        @Schema(description = "Права доступа", example = "VIEW")
        PermissionEnum permission,

        @Schema(description = "Токен шаринга")
        String token,

        @Schema(description = "Дата истечения доступа")
        LocalDateTime expiresAt,

        @Schema(description = "Дата создания")
        LocalDateTime createdAt
) {
}

