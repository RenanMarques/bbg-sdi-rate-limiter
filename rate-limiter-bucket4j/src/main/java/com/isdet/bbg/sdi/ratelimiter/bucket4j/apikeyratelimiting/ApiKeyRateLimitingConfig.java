package com.isdet.bbg.sdi.ratelimiter.bucket4j.apikeyratelimiting;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class ApiKeyRateLimitingConfig implements WebMvcConfigurer {

    private final RateLimitingService rateLimitingService;

    public ApiKeyRateLimitingConfig(RateLimitingService rateLimitingService) {
        this.rateLimitingService = rateLimitingService;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new ApiKeyRateLimitingInterceptor(rateLimitingService)).addPathPatterns("/api-key-rate-limiting/**");
    }

}
