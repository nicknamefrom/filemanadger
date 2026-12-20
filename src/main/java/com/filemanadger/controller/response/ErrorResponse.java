package com.filemanadger.controller.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;

@Schema(description = "Структура ответа с информацией об ошибке")
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ErrorResponse(
        @Schema(description = "Время возникновения ошибки (ISO-8601 UTC)", example = "2024-03-01T12:00:00Z")
        Instant timestamp,

        @Schema(description = "HTTP-код статуса", example = "400")
        int status,

        @Schema(description = "Стандартная фраза статуса", example = "Bad Request")
        String error,

        @Schema(description = "Понятное пользователю сообщение")
        String message,

        @Schema(description = "Путь запроса", example = "/api/v1/users")
        String path
) {
}
