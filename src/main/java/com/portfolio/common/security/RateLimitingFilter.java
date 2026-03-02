package com.portfolio.common.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Duration;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Simple in-memory rate limiter to protect auth/admin/public write endpoints.
 */
@Component
@RequiredArgsConstructor
public class RateLimitingFilter extends OncePerRequestFilter {

    private final RateLimiterService rateLimiterService;
    private final ObjectMapper objectMapper;

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {
        String path = request.getRequestURI();
        String method = request.getMethod();

        if (path.startsWith("/h2-console")) {
            filterChain.doFilter(request, response);
            return;
        }

        LimitRule rule = resolveRule(path, method);
        if (rule == null) {
            filterChain.doFilter(request, response);
            return;
        }

        String key = rule.keyPrefix + ":" + resolveClientKey(request, rule.useAuthenticatedUserKey);
        boolean allowed = rateLimiterService.allow(key, rule.maxRequests, rule.window);
        if (allowed) {
            filterChain.doFilter(request, response);
            return;
        }

        response.setStatus(429);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("message", "Too many requests. Please try again shortly.");
        body.put("status", 429);
        body.put("timestamp", Instant.now().toString());
        response.getWriter().write(objectMapper.writeValueAsString(body));
    }

    private LimitRule resolveRule(String path, String method) {
        if ("/api/auth/login".equals(path)) {
            return new LimitRule("auth-login", 5, Duration.ofMinutes(1), false);
        }
        if (path.startsWith("/api/auth/")) {
            return new LimitRule("auth", 30, Duration.ofMinutes(1), false);
        }
        if (path.startsWith("/api/admin/")) {
            return new LimitRule("admin", 120, Duration.ofMinutes(1), true);
        }
        boolean writeMethod = "POST".equals(method) || "PUT".equals(method) || "PATCH".equals(method) || "DELETE".equals(method);
        if (writeMethod && (path.startsWith("/api/blogs/") || path.startsWith("/api/study/"))) {
            return new LimitRule("public-write", 80, Duration.ofMinutes(1), false);
        }
        return null;
    }

    private String resolveClientKey(HttpServletRequest request, boolean preferAuthenticatedUser) {
        if (preferAuthenticatedUser) {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication != null && authentication.isAuthenticated()) {
                return "user:" + authentication.getName();
            }
        }
        String forwardedFor = request.getHeader("X-Forwarded-For");
        if (forwardedFor != null && !forwardedFor.isBlank()) {
            return "ip:" + forwardedFor.split(",")[0].trim();
        }
        return "ip:" + request.getRemoteAddr();
    }

    private record LimitRule(String keyPrefix, int maxRequests, Duration window, boolean useAuthenticatedUserKey) {
    }
}
