import java.util.*;
import java.util.concurrent.*;

public class DNSCache {
    // Custom Entry to store metadata
    class DNSEntry {
        String ip;
        long expiryTime;

        DNSEntry(String ip, int ttlSeconds) {
            this.ip = ip;
            this.expiryTime = System.currentTimeMillis() + (ttlSeconds * 1000L);
        }

        boolean isExpired() {
            return System.currentTimeMillis() > expiryTime;
        }
    }

    private final int MAX_CAPACITY;
    private final Map<String, DNSEntry> cache;
    private long hits = 0;
    private long misses = 0;

    public DNSCache(int capacity) {
        this.MAX_CAPACITY = capacity;
        // LinkedHashMap with accessOrder=true handles LRU automatically
        this.cache = new LinkedHashMap<String, DNSEntry>(capacity, 0.75f, true) {
            @Override
            protected boolean removeEldestEntry(Map.Entry<String, DNSEntry> eldest) {
                return size() > MAX_CAPACITY;
            }
        };
    }

    public synchronized String resolve(String domain) {
        DNSEntry entry = cache.get(domain);

        if (entry != null && !entry.isExpired()) {
            hits++;
            return entry.ip + " (Cache HIT)";
        }

        // Handle Miss or Expiry
        misses++;
        if (entry != null) cache.remove(domain); // Remove expired entry

        String ip = queryUpstreamDNS(domain); // Simulated 100ms call
        cache.put(domain, new DNSEntry(ip, 300)); // Default 300s TTL
        return ip + " (Cache MISS/REFRESHED)";
    }

    private String queryUpstreamDNS(String domain) {
        // Simulate network latency
        try { Thread.sleep(100); } catch (InterruptedException e) {}
        return "172.217.14." + (new Random().nextInt(255));
    }

    public void getCacheStats() {
        double total = hits + misses;
        double hitRate = (total == 0) ? 0 : (hits / total) * 100;
        System.out.printf("Stats - Hit Rate: %.1f%%, Hits: %d, Misses: %d%n", hitRate, hits, misses);
    }
}
