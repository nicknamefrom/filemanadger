package com.filemanadger.security;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Ограничение числа запросов с одного IP за минуту (лаб. №7).
 */
@Slf4j
@Service
public class IpRateLimitService {

    public static final String MSG_RATE_LIMIT = "Request limit exceeded";

    private final Map<String, Integer> requestCounts = new ConcurrentHashMap<>();
    private final Map<String, LocalDateTime> windowEndByIp = new ConcurrentHashMap<>();

    private final int maxRequestsPerMinute;

    public IpRateLimitService(
            @Value("${app.security.rate-limit-per-minute:20}") int maxRequestsPerMinute
    ) {
        this.maxRequestsPerMinute = maxRequestsPerMinute;
    }

    /**
     * @return true, если запрос разрешён; false, если лимит исчерпан
     */
    public boolean tryConsume(String ip) {
        if (ip == null || ip.isBlank()) {
            ip = "unknown";
        }
        LocalDateTime now = LocalDateTime.now();
        synchronized (lockFor(ip)) {
            LocalDateTime windowEnd = windowEndByIp.get(ip);
            if (windowEnd == null || !windowEnd.isAfter(now)) {
                requestCounts.put(ip, 0);
                windowEndByIp.put(ip, now.plusMinutes(1));
            }
            int count = requestCounts.getOrDefault(ip, 0);
            if (count >= maxRequestsPerMinute) {
                log.warn("Rate limit exceeded for IP: {}", ip);
                return false;
            }
            requestCounts.put(ip, count + 1);
            return true;
        }
    }

    private static final Map<String, Object> locks = new ConcurrentHashMap<>();

    private static Object lockFor(String ip) {
        return locks.computeIfAbsent(ip, k -> new Object());
    }
}
