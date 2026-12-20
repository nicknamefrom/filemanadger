package com.filemanadger.logging;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Пишет в MDC поля для структурированных JSON-логов: method, path, statusCode, durationMs.
 */
@Slf4j
@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 20)
public class RequestResponseLoggingFilter extends OncePerRequestFilter {

    public static final String MDC_METHOD = "method";
    public static final String MDC_PATH = "path";
    public static final String MDC_STATUS_CODE = "statusCode";
    public static final String MDC_DURATION_MS = "durationMs";

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        long start = System.nanoTime();
        String method = request.getMethod();
        String pathForLog = SensitiveDataMasker.maskUri(request.getRequestURI()
                + (request.getQueryString() != null ? "?" + request.getQueryString() : ""));

        MDC.put(MDC_METHOD, method);
        MDC.put(MDC_PATH, pathForLog);

        HttpStatusCaptureResponseWrapper wrapped = new HttpStatusCaptureResponseWrapper(response);
        try {
            filterChain.doFilter(request, wrapped);
        } finally {
            long durationMs = (System.nanoTime() - start) / 1_000_000;
            int status = wrapped.getCapturedStatus();
            MDC.put(MDC_STATUS_CODE, String.valueOf(status));
            MDC.put(MDC_DURATION_MS, String.valueOf(durationMs));

            // Одна строка на каждый HTTP-запрос (в т.ч. GET из Swagger), иначе при root=INFO файл не рос
            if (status >= 500) {
                log.error("HTTP {} {} — статус {} ({} ms)", method, pathForLog, status, durationMs);
            } else if (status >= 400) {
                if (status == 404) {
                    log.warn("Доступ к несуществующему ресурсу: {} {} — {} ({} ms)", method, pathForLog, status, durationMs);
                } else {
                    log.warn("Клиентская ошибка: {} {} — статус {} ({} ms)", method, pathForLog, status, durationMs);
                }
            } else {
                log.info("HTTP {} {} — статус {} ({} ms)", method, pathForLog, status, durationMs);
            }

            log.debug("Запрос {} {} завершён за {} мс, статус {}", method, pathForLog, durationMs, status);

            MDC.remove(MDC_METHOD);
            MDC.remove(MDC_PATH);
            MDC.remove(MDC_STATUS_CODE);
            MDC.remove(MDC_DURATION_MS);
        }
    }
}
