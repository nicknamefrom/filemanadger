package com.filemanadger.service;

import com.filemanadger.controller.request.UserRequest;
import com.filemanadger.controller.response.UserResponse;

import java.util.List;
import java.util.UUID;

public interface UserService {
    List<UserResponse> getAllUsers();

    UserResponse getUserById(UUID userId);

    UserResponse addUser(UserRequest request);

    UserResponse updateUser(UUID userId, UserRequest request);

    void deleteUserById(UUID userId);
}

