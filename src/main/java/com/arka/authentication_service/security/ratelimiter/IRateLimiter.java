package com.arka.authentication_service.security.ratelimiter;

import io.github.bucket4j.Bucket;

public interface IRateLimiter {
    Bucket createBucket();
    boolean tryConsume(String key);
}
