package com.filemanadger.enums;

/**
 * Роли RBAC (лабораторная работа №6). В Spring Security используются как ROLE_USER / ROLE_ADMIN.
 */
public enum Role {
    USER,
    ADMIN;

    public String springAuthority() {
        return "ROLE_" + name();
    }
}
