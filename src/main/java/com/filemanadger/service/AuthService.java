package com.filemanadger.service;

import com.filemanadger.controller.request.LoginRequest;
import com.filemanadger.controller.request.RegisterRequest;
import com.filemanadger.controller.response.LoginResponse;

import java.util.Optional;

public interface AuthService {

    void register(RegisterRequest request);

    /**
     * При успехе — сообщение и JWT; при неверных учётных данных — пустой Optional.
     */
    Optional<LoginResponse> login(LoginRequest request);

    Optional<LoginResponse> refresh(String refreshToken);
}
