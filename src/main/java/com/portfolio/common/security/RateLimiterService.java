package com.portfolio.common.security;

import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

@Service
public class RateLimiterService {

    private final Map<String, WindowCounter> counters = new ConcurrentHashMap<>();

    public boolean allow(String key, int maxRequests, Duration window) {
        long now = System.currentTimeMillis();
        WindowCounter current = counters.compute(key, (k, existing) -> {
            if (existing == null || existing.isExpired(now)) {
                return new WindowCounter(now + window.toMillis());
            }
            return existing;
        });

        int count = current.count.incrementAndGet();
        return count <= maxRequests;
    }

    private static final class WindowCounter {
        private final long expiresAt;
        private final AtomicInteger count = new AtomicInteger(0);

        private WindowCounter(long expiresAt) {
            this.expiresAt = expiresAt;
        }

        private boolean isExpired(long now) {
            return now >= expiresAt;
        }
    }
}
