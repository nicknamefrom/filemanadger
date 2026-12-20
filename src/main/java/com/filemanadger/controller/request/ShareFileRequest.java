package com.filemanadger.controller.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

@Schema(description = "Выдача прав на файл другому пользователю")
public record ShareFileRequest(
        @NotBlank
        @Schema(description = "Имя пользователя, которому выдаются права", example = "colleague")
        String targetUsername,

        @NotNull
        @Schema(description = "Маска прав: READ, WRITE, DELETE, SHARE (через запятую)", example = "READ")
        String permissions,

        @Schema(description = "Срок действия права (опционально; не позже срока жизни файла, иначе = срок файла)")
        LocalDateTime expiresAt
) {
}
