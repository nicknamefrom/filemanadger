package com.filemanadger.controller.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "Данные для регистрации: уникальное имя пользователя и пароль, соответствующий требованиям безопасности.")
public record RegisterRequest(
        @NotBlank(message = "Укажите имя пользователя")
        @Size(max = 255)
        @Schema(description = "Имя пользователя (логин)", example = "student1")
        String username,

        @NotBlank(message = "Укажите пароль")
        @Schema(description = "Пароль: не менее 8 символов, буквы и цифры", example = "StrongPass123!")
        String password
) {
}
