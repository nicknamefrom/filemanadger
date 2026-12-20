package com.filemanadger.service;

import com.filemanadger.controller.request.UpdateAccessLevelRequest;
import com.filemanadger.controller.response.AdminUserSummaryResponse;
import com.filemanadger.entity.User;

import java.util.List;
import java.util.UUID;

public interface AdminUserService {

    List<AdminUserSummaryResponse> listUsers(User admin);

    AdminUserSummaryResponse updateAccessLevel(UUID userId, UpdateAccessLevelRequest request, User admin);
}
