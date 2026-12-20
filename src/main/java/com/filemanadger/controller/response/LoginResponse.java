package com.filemanadger.controller.response;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Успешный вход: сообщение и JWT для доступа к защищённым API")
public record LoginResponse(
        @Schema(description = "Текст сообщения", example = "Аутентификация выполнена успешно")
        String message,

        @Schema(description = "JWT access token (Bearer)", example = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...")
        String accessToken,

        @Schema(description = "JWT refresh token")
        String refreshToken
) {
}
