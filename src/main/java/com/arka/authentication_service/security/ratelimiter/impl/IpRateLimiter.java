package com.arka.authentication_service.security.ratelimiter.impl;

import com.arka.authentication_service.security.exception.TooManyRequestsException;
import com.arka.authentication_service.security.ratelimiter.base.InMemoryRateLimiter;
import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import org.springframework.stereotype.Component;

import java.time.Duration;

@Component
public class IpRateLimiter extends InMemoryRateLimiter {

    @Override
    public Bucket createBucket() {
        Bandwidth limit = Bandwidth.builder()
                .capacity(60)
                .refillIntervally(1, Duration.ofSeconds(1))
                .build();

        return Bucket.builder().addLimit(limit).build();
    }

    public void check(String key){
        if (!tryConsume(key)) throw new TooManyRequestsException("Too many requests from this IP address");
    }
}
