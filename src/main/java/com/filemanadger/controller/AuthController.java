package com.filemanadger.controller;

import com.filemanadger.controller.request.LoginRequest;
import com.filemanadger.controller.request.RegisterRequest;
import com.filemanadger.controller.response.ApiMessageResponse;
import com.filemanadger.controller.response.LoginResponse;
import com.filemanadger.monitoring.SecurityMetricsService;
import com.filemanadger.security.LoginAttemptService;
import com.filemanadger.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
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
@RequiredArgsConstructor
@RequestMapping("/api/v1/auth")
@Tag(name = "Аутентификация", description = "Регистрация, вход и выдача JWT")
public class AuthController {

    private static final ApiMessageResponse REGISTER_OK =
            new ApiMessageResponse("Пользователь успешно зарегистрирован");
    private static final ApiMessageResponse LOGIN_FAIL =
            new ApiMessageResponse("Неверное имя пользователя или пароль");

    private final AuthService authService;
    private final LoginAttemptService loginAttemptService;
    private final SecurityMetricsService securityMetricsService;

    @Operation(
            summary = "Регистрация пользователя",
            description = "Создаёт учётную запись: имя пользователя и пароль. Пароль проверяется на длину (не менее 8 символов), наличие букв и цифр, затем сохраняется в виде BCrypt-хеша."
    )
    @ApiResponse(
            responseCode = "200",
            description = "Регистрация прошла успешно",
            content = @Content(
                    schema = @Schema(implementation = ApiMessageResponse.class),
                    examples = @ExampleObject(
                            name = "Успех",
                            value = "{\"message\": \"Пользователь успешно зарегистрирован\"}"
                    )
            )
    )
    @ApiResponse(
            responseCode = "400",
            description = "Пароль не соответствует требованиям или тело запроса некорректно",
            content = @Content(
                    schema = @Schema(implementation = ApiMessageResponse.class),
                    examples = @ExampleObject(
                            name = "Слабый пароль",
                            value = "{\"message\": \"Password does not meet security requirements\"}"
                    )
            )
    )
    @ApiResponse(
            responseCode = "409",
            description = "Пользователь с таким именем уже существует",
            content = @Content(
                    schema = @Schema(implementation = ApiMessageResponse.class),
                    examples = @ExampleObject(
                            name = "Конфликт",
                            value = "{\"message\": \"Имя пользователя уже занято\"}"
                    )
            )
    )
    @PostMapping("/register")
    public ResponseEntity<ApiMessageResponse> register(
            @Valid
            @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "Имя пользователя и пароль для новой учётной записи", required = true)
            @RequestBody RegisterRequest request) {
        authService.register(request);
        return ResponseEntity.status(HttpStatus.OK).body(REGISTER_OK);
    }

    @Operation(
            summary = "Вход в систему",
            description = "Проверяет имя пользователя и пароль по сохранённому BCrypt-хешу, возвращает JWT для защищённых методов (например /api/v1/files). При неверных данных ответ ошибки всегда одинаковый."
    )
    @ApiResponse(
            responseCode = "200",
            description = "Учётные данные верны, выдан JWT",
            content = @Content(
                    schema = @Schema(implementation = LoginResponse.class),
                    examples = @ExampleObject(
                            name = "Успех",
                            value = "{\"message\": \"Аутентификация выполнена успешно\", \"accessToken\": \"eyJhbGciOiJIUzI1NiJ9...\"}"
                    )
            )
    )
    @ApiResponse(
            responseCode = "401",
            description = "Неверное имя пользователя или пароль (текст ошибки всегда одинаковый)",
            content = @Content(
                    schema = @Schema(implementation = ApiMessageResponse.class),
                    examples = @ExampleObject(
                            name = "Ошибка входа",
                            value = "{\"message\": \"Неверное имя пользователя или пароль\"}"
                    )
            )
    )
    @ApiResponse(
            responseCode = "429",
            description = "Слишком много попыток входа или учётная запись временно заблокирована",
            content = @Content(
                    schema = @Schema(implementation = ApiMessageResponse.class),
                    examples = {
                            @ExampleObject(
                                    name = "Лимит попыток",
                                    value = "{\"message\": \"Too many login attempts. Please try again later.\"}"
                            ),
                            @ExampleObject(
                                    name = "Блокировка",
                                    value = "{\"message\": \"Account temporarily blocked due to multiple failed login attempts\"}"
                            )
                    }
            )
    )
    @PostMapping("/login")
    public ResponseEntity<?> login(
            @Valid
            @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "Имя пользователя и пароль", required = true)
            @RequestBody LoginRequest request) {
        String username = request.username().trim();
        securityMetricsService.recordLoginAttempt();
        if (loginAttemptService.isBlocked(username)) {
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                    .body(new ApiMessageResponse(LoginAttemptService.MSG_ACCOUNT_BLOCKED));
        }
        var result = authService.login(request);
        if (result.isPresent()) {
            loginAttemptService.loginSucceeded(username);
            return ResponseEntity.ok(result.get());
        }
        loginAttemptService.loginFailed(username);
        if (loginAttemptService.isBlocked(username)) {
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                    .body(new ApiMessageResponse(LoginAttemptService.MSG_TOO_MANY_ATTEMPTS));
        }
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(LOGIN_FAIL);
    }
}
