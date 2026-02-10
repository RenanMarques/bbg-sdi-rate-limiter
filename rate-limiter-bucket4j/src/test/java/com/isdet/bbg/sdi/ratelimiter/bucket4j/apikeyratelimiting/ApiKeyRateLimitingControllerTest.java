package com.isdet.bbg.sdi.ratelimiter.bucket4j.apikeyratelimiting;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

import java.util.stream.Stream;

import static com.isdet.bbg.sdi.ratelimiter.bucket4j.apikeyratelimiting.ApiKeysPopulatorRunner.*;
import static com.isdet.bbg.sdi.ratelimiter.bucket4j.apikeyratelimiting.RateLimitingService.ApiClientPlan.*;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
public class ApiKeyRateLimitingControllerTest {

    private static final String PING_ENDPOINT = "/api-key-rate-limiting/ping";

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DirtiesContext
    void whenApiKeyNotInformed_thenErrorBadRequest() throws Exception {
        mockMvc.perform(get(PING_ENDPOINT))
                .andExpect(status().isBadRequest())
                .andExpect(status().reason("Client unidentified: missing header api-key"));
    }

    @Test
    @DirtiesContext
    void whenApiKeyDoesNotMatch_theErrorUnauthorized() throws Exception {
        String wrongKey = "019c495a-c975-7e4d-b4b9-3250bed316ea";
        mockMvc.perform(get(PING_ENDPOINT).header("api-key", wrongKey))
                .andExpect(status().isUnauthorized());
    }

    @ParameterizedTest
    @DirtiesContext
    @MethodSource("plansAndApiKeys")
    void whenSpammingRequests_getRateLimited(RateLimitingService.ApiClientPlan plan, String apiKey) throws Exception {
        // Returns 200 Ok while under threshold
        Long limit = plan.getRequestLimit();
        for(int i = 0; i < limit; i++) {
            mockMvc.perform(get(PING_ENDPOINT).header("api-key", apiKey))
                    .andExpect(status().isOk());
        }

        // Returns 429 Too Many Requests after threshold is exceeded
        mockMvc.perform(get(PING_ENDPOINT).header("api-key", apiKey))
                .andExpect(status().isTooManyRequests())
                .andExpect(header().exists("X-Rate-Limit-Retry-After-Seconds"));
    }

    private static Stream<Arguments> plansAndApiKeys() {
        return Stream.of(
                arguments(FREE, API_KEY_FREE),
                arguments(BASIC, API_KEY_BASIC),
                arguments(PRO, API_KEY_PRO),
                arguments(ELITE, API_KEY_ELITE)
        );
    }

}
