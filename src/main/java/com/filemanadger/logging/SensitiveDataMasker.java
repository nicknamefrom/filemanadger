package com.filemanadger.logging;

import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Маскирует чувствительные поля в строках перед записью в лог.
 */
public final class SensitiveDataMasker {

    private static final String MASK = "[MASKED]";
    private static final Set<String> SENSITIVE_KEYS = Set.of(
            "password", "token", "creditcard", "credit_card", "accesstoken", "refreshtoken",
            "secret", "authorization", "apikey", "api_key"
    );

    private static final Pattern QUERY_PARAM = Pattern.compile(
            "(?:^|&)([^=&]+)=([^&]*)",
            Pattern.CASE_INSENSITIVE
    );

    private SensitiveDataMasker() {
    }

    public static String maskUri(String uri) {
        if (uri == null || uri.isEmpty()) {
            return uri;
        }
        int q = uri.indexOf('?');
        if (q < 0) {
            return uri;
        }
        String base = uri.substring(0, q + 1);
        String query = uri.substring(q + 1);
        if (query.isEmpty()) {
            return base;
        }
        Matcher m = QUERY_PARAM.matcher(query);
        StringBuilder sb = new StringBuilder(base);
        boolean first = true;
        while (m.find()) {
            if (!first) {
                sb.append('&');
            }
            first = false;
            String key = m.group(1);
            String value = m.group(2);
            if (isSensitiveKey(key)) {
                sb.append(key).append('=').append(MASK);
            } else {
                sb.append(key).append('=').append(value);
            }
        }
        return sb.toString();
    }

    private static boolean isSensitiveKey(String key) {
        String normalized = key.replace('-', '_').toLowerCase(Locale.ROOT);
        if (SENSITIVE_KEYS.contains(normalized)) {
            return true;
        }
        return normalized.contains("password")
                || normalized.contains("token")
                || normalized.contains("secret");
    }
}
