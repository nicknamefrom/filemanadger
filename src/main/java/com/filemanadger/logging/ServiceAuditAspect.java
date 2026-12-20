package com.filemanadger.logging;

import jakarta.persistence.EntityNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.MDC;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * Аудит мутаций: поля userId, operation, entity, entityId в MDC для JSON-логов.
 */
@Slf4j
@Aspect
@Component
public class ServiceAuditAspect {

    public static final String MDC_USER_ID = "userId";
    public static final String MDC_OPERATION = "operation";
    public static final String MDC_ENTITY = "entity";
    public static final String MDC_ENTITY_ID = "entityId";

    @Around(
            "execution(* com.filemanadger.service.impl..*.add*(..)) || "
                    + "execution(* com.filemanadger.service.impl..*.update*(..)) || "
                    + "execution(* com.filemanadger.service.impl..*.delete*(..))"
    )
    public Object aroundMutations(ProceedingJoinPoint joinPoint) throws Throwable {
        String signature = joinPoint.getSignature().toShortString();
        long start = System.nanoTime();
        putAuditMdc(joinPoint);
        try {
            Object result = joinPoint.proceed();
            log.info("Операция с данными выполнена успешно");
            return result;
        } catch (EntityNotFoundException ex) {
            log.warn("Ресурс не найден: {}", ex.getMessage());
            throw ex;
        } catch (DataIntegrityViolationException ex) {
            log.warn("Нарушение уникальности или целостности данных");
            throw ex;
        } catch (Exception ex) {
            log.error("Сбой при выполнении операции", ex);
            throw ex;
        } finally {
            long ms = (System.nanoTime() - start) / 1_000_000;
            if (log.isDebugEnabled()) {
                log.debug("Сервисный метод {} за {} мс", signature, ms);
            }
            clearAuditMdc();
        }
    }

    private void putAuditMdc(ProceedingJoinPoint joinPoint) {
        MDC.put(MDC_USER_ID, "anonymous");
        String methodName = joinPoint.getSignature().getName();
        MDC.put(MDC_OPERATION, mapOperation(methodName));
        MDC.put(MDC_ENTITY, inferEntityName(joinPoint));
        String entityId = inferEntityId(joinPoint.getArgs());
        if (entityId != null) {
            MDC.put(MDC_ENTITY_ID, entityId);
        }
    }

    private void clearAuditMdc() {
        MDC.remove(MDC_USER_ID);
        MDC.remove(MDC_OPERATION);
        MDC.remove(MDC_ENTITY);
        MDC.remove(MDC_ENTITY_ID);
    }

    private static String mapOperation(String methodName) {
        String m = methodName.toLowerCase();
        if (m.startsWith("add")) {
            return "ADD";
        }
        if (m.startsWith("update")) {
            return "UPDATE";
        }
        if (m.startsWith("delete")) {
            return "DELETE";
        }
        return methodName.toUpperCase();
    }

    private static String inferEntityName(ProceedingJoinPoint joinPoint) {
        String simple = joinPoint.getSignature().getDeclaringType().getSimpleName();
        String n = simple.replaceAll("Impl$", "");
        n = n.replaceAll("Service$", "");
        return n.isEmpty() ? simple : n;
    }

    private static String inferEntityId(Object[] args) {
        if (args == null) {
            return null;
        }
        for (Object arg : args) {
            if (arg == null) {
                continue;
            }
            if (arg instanceof UUID u) {
                return u.toString();
            }
            if (arg instanceof Long l) {
                return l.toString();
            }
            if (arg instanceof Integer i) {
                return i.toString();
            }
        }
        return null;
    }
}
