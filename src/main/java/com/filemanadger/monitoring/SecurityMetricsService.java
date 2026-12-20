package com.filemanadger.monitoring;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.stereotype.Service;

@Service
public class SecurityMetricsService {

    private final Counter loginAttempts;

    public SecurityMetricsService(MeterRegistry registry) {
        this.loginAttempts = registry.counter("security.login.attempts");
    }

    public void recordLoginAttempt() {
        loginAttempts.increment();
    }
}
