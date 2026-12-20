package com.filemanadger.security;

/**
 * Уровни доступа (курсовая): 1 — обычный, 2 — ГОСТ, 3 — админ (контекстные правила из yaml).
 */
public final class AccessLevels {

    public static final int MIN = 1;
    public static final int MAX = 3;

    /** Обычный пользователь: AES / ChaCha по правилам файла */
    public static final int USER = 1;

    /** Повышенный: всегда ГОСТ при загрузке */
    public static final int GOST = 2;

    /** Администратор: выбор алгоритма по encryption-rules.yaml */
    public static final int ADMIN = 3;

    private AccessLevels() {
    }

    public static void requireValid(int level) {
        if (level < MIN || level > MAX) {
            throw new IllegalArgumentException("Уровень доступа должен быть от " + MIN + " до " + MAX);
        }
    }

    public static String label(int level) {
        return switch (level) {
            case USER -> "1 — обычный";
            case GOST -> "2 — ГОСТ";
            case ADMIN -> "3 — админ (правила yaml)";
            default -> String.valueOf(level);
        };
    }
}
