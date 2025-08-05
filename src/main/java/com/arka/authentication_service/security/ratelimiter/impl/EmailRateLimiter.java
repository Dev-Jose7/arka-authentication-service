package com.arka.authentication_service.security.ratelimiter.impl;

import com.arka.authentication_service.security.exception.TooManyRequestsException;
import com.arka.authentication_service.security.ratelimiter.base.InMemoryRateLimiter;
import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import org.springframework.stereotype.Component;

import java.time.Duration;

@Component
public class EmailRateLimiter extends InMemoryRateLimiter {

    @Override
    public Bucket createBucket() {
        Bandwidth limit = Bandwidth.builder()
                .capacity(5)
                .refillIntervally(5, Duration.ofMinutes(1))
                .build();

        return Bucket.builder().addLimit(limit).build();
    }

    public void check(String key){
        if (!tryConsume(key)) throw new TooManyRequestsException("Too many attempts for this email");
    }
}
