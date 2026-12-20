package com.filemanadger.util;

/**
 * Длительность в формате с двоеточиями: {@code ЧЧ:ММ:СС} или {@code Д:ЧЧ:ММ:СС}.
 */
public final class DurationFormat {

    private DurationFormat() {
    }

    public static long parseToSeconds(String input) {
        if (input == null || input.isBlank()) {
            throw new IllegalArgumentException("Укажите срок жизни файла");
        }
        String[] parts = input.trim().split(":");
        if (parts.length < 1 || parts.length > 4) {
            throw new IllegalArgumentException("Формат: ЧЧ:ММ:СС или Д:ЧЧ:ММ:СС (например 168:00:00 или 7:00:00:00)");
        }

        long days = 0;
        long hours = 0;
        long minutes = 0;
        long seconds = 0;

        if (parts.length == 4) {
            days = parsePart(parts[0], "дни");
            hours = parsePart(parts[1], "часы");
            minutes = parsePart(parts[2], "минуты");
            seconds = parsePart(parts[3], "секунды");
        } else if (parts.length == 3) {
            hours = parsePart(parts[0], "часы");
            minutes = parsePart(parts[1], "минуты");
            seconds = parsePart(parts[2], "секунды");
        } else if (parts.length == 2) {
            minutes = parsePart(parts[0], "минуты");
            seconds = parsePart(parts[1], "секунды");
        } else {
            seconds = parsePart(parts[0], "секунды");
        }

        long total = days * 86_400L + hours * 3_600L + minutes * 60L + seconds;
        if (total <= 0) {
            throw new IllegalArgumentException("Срок жизни должен быть больше нуля");
        }
        return total;
    }

    public static String formatSeconds(long totalSeconds) {
        if (totalSeconds <= 0) {
            return "0:00:00";
        }
        long days = totalSeconds / 86_400L;
        long rem = totalSeconds % 86_400L;
        long hours = rem / 3_600L;
        rem %= 3_600L;
        long minutes = rem / 60L;
        long seconds = rem % 60L;
        if (days > 0) {
            return String.format("%d:%02d:%02d:%02d", days, hours, minutes, seconds);
        }
        return String.format("%d:%02d:%02d", hours, minutes, seconds);
    }

    private static long parsePart(String value, String label) {
        try {
            long n = Long.parseLong(value.trim());
            if (n < 0) {
                throw new IllegalArgumentException("Отрицательное значение: " + label);
            }
            return n;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Некорректное число в поле «" + label + "»: " + value);
        }
    }
}
