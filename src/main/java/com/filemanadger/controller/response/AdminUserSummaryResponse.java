package com.filemanadger.controller.response;

import com.filemanadger.enums.Role;

import java.util.UUID;

public record AdminUserSummaryResponse(
        UUID id,
        String username,
        Role role,
        int accessLevel
) {
}
