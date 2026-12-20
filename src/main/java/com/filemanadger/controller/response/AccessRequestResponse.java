package com.filemanadger.controller.response;

import com.filemanadger.enums.AccessRequestStatusEnum;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;
import java.util.UUID;

@Schema(description = "Объект ответа запроса на доступ к файлу")
public record AccessRequestResponse(
        @Schema(description = "Уникальный идентификатор запроса", example = "3fa85f64-5717-4562-b3fc-2c963f66afa6")
        UUID id,

        @Schema(description = "ID файла", example = "3fa85f64-5717-4562-b3fc-2c963f66afa6")
        UUID fileId,

        @Schema(description = "ID пользователя, который запросил доступ", example = "3fa85f64-5717-4562-b3fc-2c963f66afa6")
        UUID userId,

        @Schema(description = "Статус запроса", example = "PENDING")
        AccessRequestStatusEnum status,

        @Schema(description = "Сообщение запроса")
        String requestMessage,

        @Schema(description = "ID пользователя, который рассмотрел запрос")
        UUID reviewedById,

        @Schema(description = "Сообщение ответа владельца файла")
        String responseMessage,

        @Schema(description = "Дата рассмотрения")
        LocalDateTime reviewedAt,

        @Schema(description = "Дата истечения срока запроса")
        LocalDateTime expiresAt,

        @Schema(description = "Дата создания")
        LocalDateTime createdAt
) {
}

