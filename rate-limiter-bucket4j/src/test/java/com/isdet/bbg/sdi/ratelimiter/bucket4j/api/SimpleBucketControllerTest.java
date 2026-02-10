package com.isdet.bbg.sdi.ratelimiter.bucket4j.api;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
public class SimpleBucketControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DirtiesContext
    void whenCallEndpoint_thenGetAnswer() throws Exception {
        mockMvc.perform(get("/api/ping")).andExpect(status().isOk());
    }

    @Test
    @DirtiesContext
    void whenExceedsRateLimitingThreshold_thenRequestIsRateLimited() throws Exception {
        // Perform allowed requests (5 in a minute)
        for(int i = 0 ; i < 5; i++) {
            mockMvc.perform(get("/api/ping"))
                    .andExpect(status().isOk())
                    .andExpect(header().exists("X-Rate-Limit-Remaining"));
        }

        // Next request should be rate-limited
        mockMvc.perform(get("/api/ping"))
                .andExpect(status().is(429))
                .andExpect(header().exists("X-Rate-Limit-Retry-After-Seconds"));
    }

}
