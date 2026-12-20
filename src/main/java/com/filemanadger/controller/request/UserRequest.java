package com.filemanadger.controller.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Schema(description = "Запрос объекта пользователя на создание или обновление")
public record UserRequest(
        @NotBlank(message = "Email обязателен")
        @Email(message = "email неверный")
        @Pattern(
                regexp = "^[A-Za-z0-9._-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$",
                message = "email неверный"
        )
        @Size(max = 255, message = "Email не должен превышать 255 символов")
        @Schema(description = "Email пользователя (должен быть уникальным)", example = "new.user.2026@example.com")
        String email,

        @NotBlank(message = "Пароль обязателен (hash)")
        @Schema(description = "Пароль пользователя в виде hash", example = "$2a$10$...")
        String passwordHash,

        @Schema(description = "Полное имя пользователя", example = "John Doe")
        String fullName,

        @NotNull(message = "Флаг активности обязателен")
        @Schema(description = "Активен ли пользователь", example = "true")
        Boolean isActive
) {
}

