package com.filemanadger.controller.response;

import java.time.LocalDateTime;

public record FileAclEntryResponse(
        String username,
        String permissions,
        LocalDateTime expiresAt
) {
}
