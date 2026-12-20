package com.filemanadger.controller.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;
import java.util.UUID;

@Schema(description = "Объект ответа файла")
public record FileResponse(
        @Schema(description = "Уникальный идентификатор файла", example = "3fa85f64-5717-4562-b3fc-2c963f66afa6")
        UUID id,

        @Schema(description = "ID владельца", example = "3fa85f64-5717-4562-b3fc-2c963f66afa7")
        UUID ownerId,

        @Schema(description = "Имя файла", example = "report.pdf")
        String filename,

        @Schema(description = "Размер файла в байтах", example = "123456")
        Long fileSize,

        @Schema(description = "Путь хранения")
        String storagePath,

        @Schema(description = "Алгоритм хэша", example = "SHA-256")
        String algorithm,

        @Schema(description = "Хэш для проверки целостности")
        String hash,

        @Schema(description = "Дата истечения доступа")
        LocalDateTime expiresAt,

        @Schema(description = "Дата создания")
        LocalDateTime createdAt
) {
}

