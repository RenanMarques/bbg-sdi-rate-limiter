package com.isdet.bbg.sdi.ratelimiter.bucket4j.apikeyratelimiting;

import io.github.bucket4j.Bucket;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class RateLimitingService {

    private final Map<String, Bucket> store = new ConcurrentHashMap<>();

    public Optional<Bucket> getBucketForApiKey(String key) {
        return store.containsKey(key) ? Optional.of(store.get(key)) : Optional.empty();
    }

    public void createBucket(String apiKey, ApiClientPlan plan) {
        Long tokensPerMinute = plan.getRequestLimit();
        Bucket bucket = Bucket.builder().addLimit(
                limit -> limit
                        .capacity(tokensPerMinute)
                        .refillIntervally(tokensPerMinute, Duration.ofSeconds(60))
        ).build();
        store.put(apiKey, bucket);
    }

    public enum ApiClientPlan {
        FREE(5L),
        BASIC(10L),
        PRO(30L),
        ELITE(60L);

        private final Long requestLimit;

        ApiClientPlan(Long requestLimit) {
            this.requestLimit = requestLimit;
        }

        public Long getRequestLimit() {
            return requestLimit;
        }
    }

}
