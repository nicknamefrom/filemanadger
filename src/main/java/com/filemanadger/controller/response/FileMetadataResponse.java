package com.filemanadger.controller.response;

import java.time.LocalDateTime;
import java.util.UUID;

public record FileMetadataResponse(
        UUID id,
        String filename,
        long fileSize,
        String algorithm,
        String mediaType,
        LocalDateTime expiresAt,
        LocalDateTime createdAt,
        boolean isOwner,
        String permissions,
        boolean canDelete,
        boolean canWrite,
        boolean canShare,
        Long uploadDurationMs
) {
}
