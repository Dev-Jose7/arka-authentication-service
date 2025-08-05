package com.arka.authentication_service.security.ratelimiter.base;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.arka.authentication_service.security.ratelimiter.IRateLimiter;
import io.github.bucket4j.Bucket;

import java.time.Duration;

public abstract class InMemoryRateLimiter implements IRateLimiter {

    private final Cache<String, Bucket> buckets = Caffeine.newBuilder()
            .expireAfterAccess(Duration.ofMinutes(10))
            .maximumSize(10_000)
            .build();

    @Override
    public boolean tryConsume(String key) {
        Bucket bucket = buckets.get(key, k -> createBucket());
        if (bucket == null) throw new IllegalStateException("Bucket no debe ser null");
        return bucket.tryConsume(1);
    }
}
