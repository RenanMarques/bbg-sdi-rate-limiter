package com.isdet.bbg.sdi.ratelimiter.bucket4j.apikeyratelimiting;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
public class ApiKeysPopulatorRunner implements ApplicationRunner {

    public static final String API_KEY_FREE = "019c48ba-367b-77b1-9e4f-88fb6b2741f9";
    public static final String API_KEY_BASIC = "019c48ba-9880-74a4-8c1e-7f88ba834197";
    public static final String API_KEY_PRO = "019c48ba-df64-7ee9-ad98-b249b4014a0a";
    public static final String API_KEY_ELITE = "019c48ba-f924-77eb-b9f0-9a205e811519";

    private final RateLimitingService rateLimitingService;

    public ApiKeysPopulatorRunner(RateLimitingService rateLimitingService) {
        this.rateLimitingService = rateLimitingService;
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {
        rateLimitingService.createBucket(API_KEY_FREE, RateLimitingService.ApiClientPlan.FREE);
        rateLimitingService.createBucket(API_KEY_BASIC, RateLimitingService.ApiClientPlan.BASIC);
        rateLimitingService.createBucket(API_KEY_PRO, RateLimitingService.ApiClientPlan.PRO);
        rateLimitingService.createBucket(API_KEY_ELITE, RateLimitingService.ApiClientPlan.ELITE);
    }

}
