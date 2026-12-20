package com.filemanadger.exception;

import com.filemanadger.controller.response.ApiMessageResponse;
import com.filemanadger.controller.response.ErrorResponse;
import jakarta.persistence.EntityNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final String BAD_REQUEST_MESSAGE = "Некорректный запрос";
    private static final String INTERNAL_SERVER_ERROR_MESSAGE = "Внутренняя ошибка сервера";

    @ExceptionHandler(WeakPasswordException.class)
    public ResponseEntity<ApiMessageResponse> handleWeakPassword(WeakPasswordException ex) {
        return ResponseEntity.badRequest().body(new ApiMessageResponse(ex.getMessage()));
    }

    @ExceptionHandler(UsernameAlreadyExistsException.class)
    public ResponseEntity<ApiMessageResponse> handleUsernameTaken(UsernameAlreadyExistsException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(new ApiMessageResponse("Имя пользователя уже занято"));
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Object> handleResponseStatus(ResponseStatusException ex, HttpServletRequest request) {
        HttpStatus status = HttpStatus.resolve(ex.getStatusCode().value());
        if (status == null) {
            status = HttpStatus.INTERNAL_SERVER_ERROR;
        }
        String message = ex.getReason() != null ? ex.getReason() : status.getReasonPhrase();
        logByStatus(status, "ResponseStatusException: {}", message);
        return buildErrorResponse(status, message, request.getRequestURI());
    }

    @ExceptionHandler(ForbiddenOperationException.class)
    public ResponseEntity<Object> handleForbidden(ForbiddenOperationException ex, HttpServletRequest request) {
        log.warn("Доступ запрещён: {}", ex.getMessage());
        return buildErrorResponse(HttpStatus.FORBIDDEN, safeMessage(ex.getMessage(), "Доступ запрещён"), request.getRequestURI());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Object> handleBadRequest(IllegalArgumentException ex, HttpServletRequest request) {
        log.error("Некорректный аргумент (валидация): {}", ex.getMessage());
        return buildErrorResponse(HttpStatus.BAD_REQUEST, safeMessage(ex.getMessage(), BAD_REQUEST_MESSAGE), request.getRequestURI());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Object> handleValidation(MethodArgumentNotValidException ex, HttpServletRequest request) {
        Map<String, String> fieldErrors = new LinkedHashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(error ->
                fieldErrors.putIfAbsent(error.getField(), error.getDefaultMessage())
        );

        String message;
        if (!fieldErrors.isEmpty()) {
            if (fieldErrors.size() == 1) {
                message = fieldErrors.values().iterator().next();
            } else {
                message = fieldErrors.entrySet()
                        .stream()
                        .map(entry -> entry.getKey() + ": " + entry.getValue())
                        .collect(Collectors.joining("; "));
            }
        } else {
            message = "Ошибка валидации запроса";
        }

        log.error("Ошибка валидации тела запроса {}: {}", request.getRequestURI(), message);
        return buildErrorResponse(HttpStatus.BAD_REQUEST, message, request.getRequestURI());
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<Object> handleConstraintViolation(ConstraintViolationException ex,
                                                            HttpServletRequest request) {
        String message = ex.getConstraintViolations()
                .stream()
                .findFirst()
                .map(violation -> violation.getMessage())
                .orElse(BAD_REQUEST_MESSAGE);
        log.error("Ошибка валидации параметров {}: {}", request.getRequestURI(), message);
        return buildErrorResponse(HttpStatus.BAD_REQUEST, message, request.getRequestURI());
    }

    @ExceptionHandler(org.hibernate.exception.ConstraintViolationException.class)
    public ResponseEntity<Object> handleHibernateConstraintViolation(org.hibernate.exception.ConstraintViolationException ex,
                                                                     HttpServletRequest request) {
        log.debug("Ограничение БД (Hibernate): {}", request.getRequestURI());
        return buildErrorResponse(HttpStatus.BAD_REQUEST, resolveDataIntegrityMessage(ex.getMessage()), request.getRequestURI());
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Object> handleBadRequestBody(HttpMessageNotReadableException ex, HttpServletRequest request) {
        log.error("Некорректное тело запроса {}", request.getRequestURI());
        return buildErrorResponse(HttpStatus.BAD_REQUEST, resolveBadRequestBodyMessage(ex), request.getRequestURI());
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<Object> handleTypeMismatch(MethodArgumentTypeMismatchException ex, HttpServletRequest request) {
        String message = "Некорректное значение параметра '" + ex.getName() + "'";
        log.error("Несоответствие типа параметра {}: {}", ex.getName(), request.getRequestURI());
        return buildErrorResponse(HttpStatus.BAD_REQUEST, message, request.getRequestURI());
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<Object> handleIllegalState(IllegalStateException ex, HttpServletRequest request) {
        log.error("Ошибка операции {}: {}", request.getRequestURI(), ex.getMessage());
        return buildErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR,
                safeMessage(ex.getMessage(), INTERNAL_SERVER_ERROR_MESSAGE), request.getRequestURI());
    }

    @ExceptionHandler(EntityNotFoundException.class)
    public ResponseEntity<Object> handleNotFound(EntityNotFoundException ex, HttpServletRequest request) {
        log.warn("Сущность не найдена: {} — {}", request.getRequestURI(), ex.getMessage());
        return buildErrorResponse(HttpStatus.NOT_FOUND, safeMessage(ex.getMessage(), "Ресурс не найден"), request.getRequestURI());
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Object> handleDataIntegrityViolation(DataIntegrityViolationException ex, HttpServletRequest request) {
        log.debug("Нарушение целостности данных при запросе {} (дубликат лога отключён — см. аудит сервиса)", request.getRequestURI());
        String rootMessage = ex.getMostSpecificCause() != null
                ? ex.getMostSpecificCause().getMessage()
                : ex.getMessage();
        return buildErrorResponse(HttpStatus.BAD_REQUEST, resolveDataIntegrityMessage(rootMessage), request.getRequestURI());
    }

    @ExceptionHandler(DataAccessException.class)
    public ResponseEntity<Object> handleDataAccess(DataAccessException ex, HttpServletRequest request) {
        log.error("Сбой доступа к данным", ex);
        return buildErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR, INTERNAL_SERVER_ERROR_MESSAGE, request.getRequestURI());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Object> handleAll(Exception ex, HttpServletRequest request) {
        log.error("Необработанное исключение", ex);
        return buildErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR, INTERNAL_SERVER_ERROR_MESSAGE, request.getRequestURI());
    }

    private void logByStatus(HttpStatus status, String format, String message) {
        if (status.is4xxClientError()) {
            log.warn(format, message);
        } else if (status.is5xxServerError()) {
            log.error(format, message);
        } else {
            log.info(format, message);
        }
    }

    private ResponseEntity<Object> buildErrorResponse(HttpStatus status, String message, String path) {
        String reason = status.getReasonPhrase() != null ? status.getReasonPhrase() : "";
        ErrorResponse body = new ErrorResponse(Instant.now(), status.value(), reason, message, path);
        return ResponseEntity.status(status).body(body);
    }

    private String resolveDataIntegrityMessage(String rawMessage) {
        if (rawMessage == null || rawMessage.isBlank()) {
            return "Нарушено ограничение целостности данных";
        }

        String normalized = rawMessage.toLowerCase(Locale.ROOT);
        if (normalized.contains("users_email_key") || normalized.contains("(email)=")) {
            return "email уже существует";
        }
        if (normalized.contains("duplicate key") || normalized.contains("повторяющееся значение ключа")) {
            return "Запись с такими уникальными данными уже существует";
        }
        return "Нарушено ограничение целостности данных";
    }

    private String resolveBadRequestBodyMessage(HttpMessageNotReadableException ex) {
        String raw = ex.getMostSpecificCause() != null
                ? ex.getMostSpecificCause().getMessage()
                : ex.getMessage();

        if (raw == null) {
            return "Некорректный формат JSON";
        }

        String normalized = raw.toLowerCase(Locale.ROOT);
        if (normalized.contains("cannot deserialize value of type") && normalized.contains("from string")) {
            return "Некорректное значение поля в JSON";
        }
        return "Некорректный формат JSON";
    }

    private String safeMessage(String message, String fallback) {
        if (message == null || message.isBlank()) {
            return fallback;
        }
        return message;
    }
}
