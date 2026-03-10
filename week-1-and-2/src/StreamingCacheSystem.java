import java.util.*;
import java.util.concurrent.*;

public class StreamingCacheSystem {
    // L1: In-Memory (Fastest, Smallest)
    private final Map<String, String> l1Cache;
    // L2: SSD-Backed Metadata (Medium Speed, Medium Capacity)
    private final Map<String, String> l2Metadata = new ConcurrentHashMap<>();
    // Access Tracker for Promotion Logic
    private final Map<String, Integer> accessCounts = new ConcurrentHashMap<>();

    private final int L1_SIZE = 10000;
    private final int PROMOTION_THRESHOLD = 5;

    public StreamingCacheSystem() {
        // LinkedHashMap with accessOrder=true is a native LRU implementation
        this.l1Cache = Collections.synchronizedMap(new LinkedHashMap<String, String>(L1_SIZE, 0.75f, true) {
            @Override
            protected boolean removeEldestEntry(Map.Entry<String, String> eldest) {
                if (size() > L1_SIZE) {
                    moveToL2(eldest.getKey(), eldest.getValue());
                    return true;
                }
                return false;
            }
        });
    }

    public String getVideo(String videoId) {
        // 1. Check L1 (O(1) - ~0.5ms)
        if (l1Cache.containsKey(videoId)) {
            return l1Cache.get(videoId) + " (L1 HIT)";
        }

        // 2. Check L2 (O(1) lookup - ~5ms)
        if (l2Metadata.containsKey(videoId)) {
            String data = l2Metadata.get(videoId);
            handlePromotion(videoId, data);
            return data + " (L2 HIT)";
        }

        // 3. Fallback to L3 (Database - ~150ms)
        String data = fetchFromDatabase(videoId);
        l2Metadata.put(videoId, data);
        return data + " (L3 HIT - Added to L2)";
    }

    private void handlePromotion(String videoId, String data) {
        int count = accessCounts.merge(videoId, 1, Integer::sum);
        if (count >= PROMOTION_THRESHOLD) {
            l1Cache.put(videoId, data);
            l2Metadata.remove(videoId);
            accessCounts.remove(videoId);
        }
    }

    private void moveToL2(String id, String data) {
        l2Metadata.put(id, data);
    }

    private String fetchFromDatabase(String id) {
        return "VideoData_" + id;
    }
}
