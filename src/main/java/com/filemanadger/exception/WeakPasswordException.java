package com.filemanadger.exception;

/**
 * Пароль не удовлетворяет минимальным требованиям (лабораторная работа №5).
 */
public class WeakPasswordException extends RuntimeException {

    public WeakPasswordException() {
        super("Password does not meet security requirements");
    }
}
