package com.filemanadger.controller.response;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Ответ с текстовым сообщением о результате операции")
public record ApiMessageResponse(
        @Schema(description = "Текст сообщения", example = "Пользователь успешно зарегистрирован")
        String message
) {
}
