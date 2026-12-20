package com.filemanadger.controller;

import com.filemanadger.controller.request.LoginRequest;
import com.filemanadger.controller.request.RefreshTokenRequest;
import com.filemanadger.controller.request.RegisterRequest;
import com.filemanadger.controller.response.ApiMessageResponse;
import com.filemanadger.controller.response.LoginResponse;
import com.filemanadger.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "Аутентификация (курсовая)", description = "JWT login и refresh")
public class CourseworkAuthController {

    private final AuthService authService;

    @Operation(summary = "Вход")
    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElse(ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(new ApiMessageResponse("Неверное имя пользователя или пароль")));
    }

    @Operation(summary = "Обновить access token")
    @PostMapping("/refresh")
    public ResponseEntity<?> refresh(@Valid @RequestBody RefreshTokenRequest request) {
        return authService.refresh(request.refreshToken())
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElse(ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(new ApiMessageResponse("Недействительный refresh token")));
    }

    @Operation(summary = "Регистрация")
    @PostMapping("/register")
    public ResponseEntity<ApiMessageResponse> register(@Valid @RequestBody RegisterRequest request) {
        authService.register(request);
        return ResponseEntity.ok(new ApiMessageResponse("Пользователь успешно зарегистрирован"));
    }
}
