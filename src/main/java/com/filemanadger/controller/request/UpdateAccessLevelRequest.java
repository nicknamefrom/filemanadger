package com.filemanadger.controller.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

@Schema(description = "Изменение уровня доступа пользователя (влияет на выбор алгоритма шифрования)")
public record UpdateAccessLevelRequest(
        @Min(1)
        @Max(2)
        @Schema(description = "1 — обычный, 2 — ГОСТ (уровень 3 только у системного admin)", example = "2")
        int accessLevel
) {
}
