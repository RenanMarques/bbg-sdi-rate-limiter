package com.isdet.bbg.sdi.ratelimiter.bucket4j.apikeyratelimiting;

import io.github.bucket4j.Bucket;
import io.github.bucket4j.ConsumptionProbe;
import io.micrometer.common.util.StringUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.Optional;

public class ApiKeyRateLimitingInterceptor implements HandlerInterceptor {

    private final RateLimitingService rateLimitingService;

    public ApiKeyRateLimitingInterceptor(RateLimitingService rateLimitingService) {
        this.rateLimitingService = rateLimitingService;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String apiKey = request.getHeader("api-key");
        if(StringUtils.isEmpty(apiKey)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Client unidentified: missing header api-key");
        }

        Optional<Bucket> bucket = rateLimitingService.getBucketForApiKey(apiKey);

        if(bucket.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Client unidentified: api-key " + apiKey + " not registered");
        } else {
            ConsumptionProbe probe = bucket.get().tryConsumeAndReturnRemaining(1);
            if(probe.isConsumed()) {
                response.addHeader("X-Rate-Limit-Remaining", String.valueOf(probe.getRemainingTokens()));
                return true;
            } else {
                Long retryAfterSeconds = probe.getNanosToWaitForRefill() / 1_000_000_000;
                response.addHeader("X-Rate-Limit-Retry-After-Seconds", String.valueOf(retryAfterSeconds));
                throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS, HttpStatus.TOO_MANY_REQUESTS.getReasonPhrase());
            }
        }
    }
}
