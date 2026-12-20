package com.filemanadger.security;

import com.filemanadger.exception.WeakPasswordException;

/**
 * Минимальные требования к паролю: длина ≥ 8, есть буквы и цифры (лаб. №5).
 */
public final class PasswordPolicy {

    private PasswordPolicy() {
    }

    public static void requireStrongPassword(String password) {
        if (password == null || password.length() < 8) {
            throw new WeakPasswordException();
        }
        boolean letter = false;
        boolean digit = false;
        for (int i = 0; i < password.length(); i++) {
            char c = password.charAt(i);
            if (Character.isLetter(c)) {
                letter = true;
            }
            if (Character.isDigit(c)) {
                digit = true;
            }
        }
        if (!letter || !digit) {
            throw new WeakPasswordException();
        }
    }
}
