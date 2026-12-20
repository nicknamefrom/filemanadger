package com.filemanadger.controller.request;

import com.filemanadger.enums.AccessRequestStatusEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.UUID;

@Schema(description = "Запрос объекта запроса на доступ к файлу")
public record AccessRequestRequest(
        @NotNull(message = "fileId обязателен")
        @Schema(description = "ID файла", example = "3fa85f64-5717-4562-b3fc-2c963f66afa6")
        UUID fileId,

        @NotNull(message = "userId обязателен")
        @Schema(description = "ID пользователя (запрашивающего доступ)", example = "3fa85f64-5717-4562-b3fc-2c963f66afa6")
        UUID userId,

        @NotNull(message = "status обязателен")
        @Schema(description = "Статус запроса", example = "PENDING")
        AccessRequestStatusEnum status,

        @NotBlank(message = "requestMessage обязателен")
        @Schema(description = "Сообщение запроса", example = "Нужен доступ для работы с файлом")
        String requestMessage,

        @Schema(description = "ID пользователя, который рассмотрел запрос")
        UUID reviewedById,

        @Schema(description = "Сообщение ответа владельца файла")
        String responseMessage,

        @Schema(description = "Дата рассмотрения")
        LocalDateTime reviewedAt,

        @Schema(description = "Дата истечения срока запроса")
        LocalDateTime expiresAt
) {
}

