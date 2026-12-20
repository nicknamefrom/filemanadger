package com.filemanadger.controller.response;

import java.time.LocalDateTime;
import java.util.UUID;

public record FileUploadResponse(
        UUID id,
        String filename,
        String algorithm,
        LocalDateTime expiresAt,
        /** Время обработки загрузки на сервере (чтение, шифрование, запись, БД), мс */
        long uploadDurationMs
) {
}
