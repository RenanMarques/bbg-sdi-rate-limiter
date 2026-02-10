package com.isdet.bbg.sdi.ratelimiter.bucket4j.simplebucket;

import io.github.bucket4j.Bucket;
import io.github.bucket4j.ConsumptionProbe;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Duration;

@RestController
@RequestMapping("/simple-bucket")
public class SimpleBucketController {

    Bucket bucket = Bucket.builder()
            .addLimit(limit ->
                    limit.capacity(5).refillIntervally(5, Duration.ofMinutes(1))
            ).build();

    @GetMapping("/ping")
    public ResponseEntity<String> ping() {
        ConsumptionProbe probe = bucket.tryConsumeAndReturnRemaining(1);
        HttpHeaders headers = new HttpHeaders();
        if(probe.isConsumed()) {
            headers.add("X-Rate-Limit-Remaining", String.valueOf(probe.getRemainingTokens()));
            return ResponseEntity.status(HttpStatus.OK).headers(headers).body("pong");
        } else {
            long retryAfterSeconds = probe.getNanosToWaitForRefill() / 1_000_000_000;
            headers.add("X-Rate-Limit-Retry-After-Seconds", String.valueOf(retryAfterSeconds));
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).headers(headers).build();
        }
    }

}
