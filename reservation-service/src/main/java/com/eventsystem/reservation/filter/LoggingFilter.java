package com.eventsystem.reservation.filter;

import io.micrometer.tracing.Tracer;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Filter to log HTTP requests with correlation IDs (trace_id and span_id).
 * Micrometer Tracing automatically propagates trace context across service boundaries.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class LoggingFilter extends OncePerRequestFilter {

    private final Tracer tracer;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        
        long startTime = System.currentTimeMillis();
        
        try {
            // Log incoming request with trace info
            String traceId = tracer.currentSpan() != null ? tracer.currentSpan().context().traceId() : "N/A";
            String spanId = tracer.currentSpan() != null ? tracer.currentSpan().context().spanId() : "N/A";
            
            log.info("Incoming request: method={}, uri={}, trace_id={}, span_id={}", 
                    request.getMethod(), 
                    request.getRequestURI(),
                    traceId,
                    spanId);
            
            filterChain.doFilter(request, response);
            
            // Log response with duration
            long duration = System.currentTimeMillis() - startTime;
            log.info("Request completed: method={}, uri={}, status={}, duration={}ms, trace_id={}", 
                    request.getMethod(), 
                    request.getRequestURI(),
                    response.getStatus(),
                    duration,
                    traceId);
                    
        } catch (Exception e) {
            long duration = System.currentTimeMillis() - startTime;
            log.error("Request failed: method={}, uri={}, duration={}ms, error={}", 
                    request.getMethod(), 
                    request.getRequestURI(),
                    duration,
                    e.getMessage(),
                    e);
            throw e;
        }
    }
    
    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        // Don't log actuator endpoints to reduce noise
        String path = request.getRequestURI();
        return path.startsWith("/actuator");
    }
}
