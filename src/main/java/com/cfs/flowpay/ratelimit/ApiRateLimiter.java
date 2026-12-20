
package com.cfs.flowpay.ratelimit;

import org.springframework.stereotype.Component;

import java.util.concurrent.ConcurrentHashMap;

@Component
public class ApiRateLimiter {

    private static final int CAPACITY = 100;

    private static final double REFILL_PER_NANO =
            100.0 / (60 * 1_000_000_000.0);

    private final ConcurrentHashMap<String, Bucket> buckets =
            new ConcurrentHashMap<>();

    public boolean allowRequest(String key) {

        Bucket bucket = buckets.computeIfAbsent(
                key, k -> new Bucket()
        );

        return bucket.tryConsume();
    }

    public long retryAfterSeconds(String key) {

        Bucket bucket = buckets.computeIfAbsent(
                key, k -> new Bucket()
        );

        return bucket.retryAfterSeconds();
    }

    private static class Bucket {

        private double tokens = CAPACITY;
        private long lastRefillTime = System.nanoTime();

        public synchronized boolean tryConsume() {

            refill();

            if (tokens >= 1) {
                tokens--;
                return true;
            }

            return false;
        }

        public synchronized long retryAfterSeconds() {

            refill();

            if (tokens >= 1) {
                return 0;
            }

            double missingTokens = 1 - tokens;

            return Math.max(
                    1,
                    (long) Math.ceil(
                            missingTokens / REFILL_PER_NANO / 1_000_000_000.0
                    )
            );
        }

        private void refill() {

            long now = System.nanoTime();

            long elapsed = now - lastRefillTime;

            tokens = Math.min(
                    CAPACITY,
                    tokens + elapsed * REFILL_PER_NANO
            );

            lastRefillTime = now;
        }
    }
}
