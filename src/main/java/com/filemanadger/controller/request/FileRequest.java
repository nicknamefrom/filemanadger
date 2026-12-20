package com.filemanadger.controller.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.UUID;

@Schema(description = "Запрос объекта файла на создание или обновление")
public record FileRequest(
        @NotNull(message = "Владелец обязателен")
        @Schema(description = "ID владельца файла", example = "3fa85f64-5717-4562-b3fc-2c963f66afa6")
        UUID ownerId,

        @NotBlank(message = "Имя файла обязателено")
        @Schema(description = "Имя файла", example = "report.pdf")
        String filename,

        @NotNull(message = "Размер файла обязателен")
        @Schema(description = "Размер файла в байтах", example = "123456")
        Long fileSize,

        @NotBlank(message = "Путь хранения обязателен")
        @Schema(description = "Путь к файлу в хранилище", example = "/storage/files/abc123")
        String storagePath,

        @NotBlank(message = "Алгоритм хэша обязателен")
        @Schema(description = "Алгоритм хэша", example = "SHA-256")
        String algorithm,

        @NotBlank(message = "Хэш обязателен")
        @Schema(description = "Хэш для проверки целостности", example = "9f8d3a...")
        String hash,

        @Schema(description = "Дата истечения доступа/срок жизни файла")
        LocalDateTime expiresAt
) {
}

