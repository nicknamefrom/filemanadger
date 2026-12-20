package com.filemanadger.exception;

/**
 * Ошибка доступа к операции или ресурсу (HTTP 403).
 */
public class ForbiddenOperationException extends RuntimeException {

    public ForbiddenOperationException(String message) {
        super(message);
    }
}
