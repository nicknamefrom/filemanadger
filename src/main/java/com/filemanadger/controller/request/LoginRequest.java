package com.filemanadger.controller.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "Учётные данные для входа в систему.")
public record LoginRequest(
        @NotBlank(message = "Укажите имя пользователя")
        @Size(max = 255)
        @Schema(description = "Имя пользователя (логин)", example = "student1")
        String username,

        @NotBlank(message = "Укажите пароль")
        @Schema(description = "Пароль", example = "StrongPass123!")
        String password
) {
}
