# rate-limiter-bucket4j

This application implements a couple of scenarios where Bucket4j is used to rate limit requests to REST APIs.

## Simple Bucket

This is the simplest scenario that implements a `SimpleBucketController` REST controller which exposes the `GET /simple-bucket/ping` endpoint.

This endpoint leverages the Bucket4j's Token Bucket algorithm implementation to rate limit the incoming requests.
If the endpoint receives more than 5 requests in a minute, it starts negating service by returning a 429 Too Many Requests response.

## API Key Rate Limiting

This scenario implemented in the `com.isdet.bbg.sdi.ratelimiter.bucket4j.apikeyratelimiting` package is a bit more complex.

Here, a similar endpoint is rate limited using the Bucket4j library, but requests are expected to inform an `api-key` header.
Each API key holds its own bucket, so the tokens are consumed individually by client (API key) and may have different capacity based on the client's plan.

If no API key is informed or the informed API key is not registered the API will return errors, respectively 400 Bad Request and 401 Unauthorized.

Key components:
- `ApiKeyRateLimitingController`: simple REST controller
- `ApiKeyRateLimitingInterceptor`: implements rate limiting logic in an interceptor, separating controller logic from rate limiting logic
- `RateLimitingService`: manages buckets individually per API key
- `ApiKeysPopulatorRunner`: feeds the RateLimitingService with keys on system startup. It mocks API key data.
