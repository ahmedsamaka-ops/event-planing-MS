package com.gestion.events.auth.metrics;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.stereotype.Component;

@Component
public class AuthMetrics {

    private final Counter loginSuccessCounter;
    private final Counter loginFailureCounter;
    private final Counter registrationCounter;
    private final Counter tokenRefreshCounter;

    public AuthMetrics(MeterRegistry registry) {
        this.loginSuccessCounter = Counter.builder("auth.login.success")
                .description("Number of successful login attempts")
                .register(registry);

        this.loginFailureCounter = Counter.builder("auth.login.failure")
                .description("Number of failed login attempts")
                .register(registry);

        this.registrationCounter = Counter.builder("auth.register")
                .description("Number of user registrations")
                .register(registry);

        this.tokenRefreshCounter = Counter.builder("auth.token.refresh")
                .description("Number of token refresh operations")
                .register(registry);
    }

    public void incrementLoginSuccess() {
        loginSuccessCounter.increment();
    }

    public void incrementLoginFailure() {
        loginFailureCounter.increment();
    }

    public void incrementRegistrations() {
        registrationCounter.increment();
    }

    public void incrementTokenRefresh() {
        tokenRefreshCounter.increment();
    }
}
