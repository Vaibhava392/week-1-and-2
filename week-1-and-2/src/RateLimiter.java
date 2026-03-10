import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicLong;

public class RateLimiter {
    // ClientID -> Their specific Token Bucket
    private final ConcurrentHashMap<String, TokenBucket> clientBuckets = new ConcurrentHashMap<>();

    private static class TokenBucket {
        final long maxCapacity;
        final double refillRatePerMs;

        // Atomic variables to handle concurrent requests to the same bucket
        private long tokens;
        private long lastRefillTimestamp;

        TokenBucket(long limit, long windowSeconds) {
            this.maxCapacity = limit;
            this.tokens = limit;
            this.refillRatePerMs = (double) limit / (windowSeconds * 1000.0);
            this.lastRefillTimestamp = System.currentTimeMillis();
        }

        /**
         * Refills tokens based on time elapsed since last request.
         * Logic: tokens = current + (time_elapsed * rate)
         */
        public synchronized boolean tryConsume() {
            long now = System.currentTimeMillis();
            long timePassed = now - lastRefillTimestamp;

            // Refill tokens based on time elapsed
            double refill = timePassed * refillRatePerMs;
            tokens = (long) Math.min(maxCapacity, tokens + refill);
            lastRefillTimestamp = now;

            if (tokens >= 1) {
                tokens--;
                return true;
            }
            return false;
        }

        public long getTokens() { return tokens; }
        public long getNextResetSecs() {
            // Estimate seconds until bucket is full again
            return (long) ((maxCapacity - tokens) / (refillRatePerMs * 1000));
        }
    }

    public String checkRateLimit(String clientId) {
        // O(1) Lookup: Find or create a bucket for the client
        TokenBucket bucket = clientBuckets.computeIfAbsent(clientId,
                k -> new TokenBucket(1000, 3600));

        if (bucket.tryConsume()) {
            return "Allowed (" + bucket.getTokens() + " remaining)";
        } else {
            return "Denied (0 remaining, retry after " + bucket.getNextResetSecs() + "s)";
        }
    }
}
