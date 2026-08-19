package com.realestate.duediligence.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.realestate.duediligence.common.util.SecurityUtils;
import com.realestate.duediligence.exception.ErrorResponse;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

@Component
public class RateLimitingFilter extends OncePerRequestFilter {

    private final ObjectMapper objectMapper;
    private final boolean enabled;
    private final int maxRequestsPerMinute;

    private final Map<String, RequestBucket> ipRequestMap = new ConcurrentHashMap<>();

    public RateLimitingFilter(
            ObjectMapper objectMapper,
            @Value("${app.rate-limiting.enabled:true}") boolean enabled,
            @Value("${app.rate-limiting.max-requests-per-minute:30}") int maxRequestsPerMinute
    ) {
        this.objectMapper = objectMapper;
        this.enabled = enabled;
        this.maxRequestsPerMinute = maxRequestsPerMinute;
    }

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain
    ) throws ServletException, IOException {
        if (!enabled || !isRateLimitedEndpoint(request.getRequestURI())) {
            filterChain.doFilter(request, response);
            return;
        }

        String clientIp = SecurityUtils.getClientIpAddress(request);
        long now = System.currentTimeMillis();

        RequestBucket bucket = ipRequestMap.compute(clientIp, (ip, currentBucket) -> {
            if (currentBucket == null || (now - currentBucket.windowStartTimestamp) > 60000) {
                return new RequestBucket(now, new AtomicInteger(1));
            } else {
                currentBucket.requestCount.incrementAndGet();
                return currentBucket;
            }
        });

        if (bucket.requestCount.get() > maxRequestsPerMinute) {
            response.setStatus(429); // 429 Too Many Requests
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);

            ErrorResponse errorResponse = ErrorResponse.builder()
                    .timestamp(Instant.now())
                    .status(429)
                    .error("TOO_MANY_REQUESTS")
                    .message("Rate limit exceeded. Please wait before retrying.")
                    .path(request.getRequestURI())
                    .build();

            objectMapper.writeValue(response.getOutputStream(), errorResponse);
            return;
        }

        filterChain.doFilter(request, response);
    }

    private boolean isRateLimitedEndpoint(String uri) {
        return uri.startsWith("/api/v1/auth/login") ||
               uri.startsWith("/api/v1/auth/register") ||
               uri.startsWith("/api/v1/auth/forgot-password") ||
               uri.startsWith("/api/v1/auth/reset-password") ||
               uri.startsWith("/api/v1/auth/verify-email") ||
               uri.startsWith("/api/v1/auth/resend-verification") ||
               uri.startsWith("/api/v1/auth/refresh");
    }

    private static class RequestBucket {
        final long windowStartTimestamp;
        final AtomicInteger requestCount;

        RequestBucket(long windowStartTimestamp, AtomicInteger requestCount) {
            this.windowStartTimestamp = windowStartTimestamp;
            this.requestCount = requestCount;
        }
    }
}
