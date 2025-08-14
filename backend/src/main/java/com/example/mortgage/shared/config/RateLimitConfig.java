package com.example.mortgage.shared.config;

import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.caffeine.CaffeineProxyManager;
import com.github.benmanes.caffeine.cache.Caffeine;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

/**
 * Configuration for rate limiting using Bucket4j.
 */
@Configuration
public class RateLimitConfig {

    @Bean
    public CaffeineProxyManager<String> proxyManager() {
        return new CaffeineProxyManager<>(
                Caffeine.newBuilder()
                        .maximumSize(100_000)
                        .expireAfterWrite(Duration.ofMinutes(10))
                        .build());
    }

    /**
     * Create a bucket for general API rate limiting.
     * Allows 100 requests per minute per user.
     */
    public Bucket createBucket(String key) {
        CaffeineProxyManager<String> proxyManager = proxyManager();

        return proxyManager.builder()
                .build(key, () -> {
                    Bandwidth limit = Bandwidth.builder()
                            .capacity(100)
                            .refillIntervally(100, Duration.ofMinutes(1))
                            .build();
                    return Bucket.builder()
                            .addLimit(limit)
                            .build();
                });
    }

    /**
     * Create a bucket for application creation rate limiting.
     * Allows 5 application creations per hour per user.
     */
    public Bucket createApplicationBucket(String key) {
        CaffeineProxyManager<String> proxyManager = proxyManager();

        return proxyManager.builder()
                .build("app_creation_" + key, () -> {
                    Bandwidth limit = Bandwidth.builder()
                            .capacity(5)
                            .refillIntervally(5, Duration.ofHours(1))
                            .build();
                    return Bucket.builder()
                            .addLimit(limit)
                            .build();
                });
    }
}
