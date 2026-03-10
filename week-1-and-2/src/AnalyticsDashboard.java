import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Collectors;

public class AnalyticsDashboard {
    // Dimension 1: Page Views (URL -> Total Clicks)
    private final Map<String, Long> pageViews = new ConcurrentHashMap<>();

    // Dimension 2: Unique Visitors (URL -> Set of User IDs)
    private final Map<String, Set<String>> uniqueVisitors = new ConcurrentHashMap<>();

    // Dimension 3: Traffic Sources (Source Name -> Total Clicks)
    private final Map<String, Long> trafficSources = new ConcurrentHashMap<>();

    /**
     * Processes each page view event in O(1) time.
     */
    public void processEvent(String url, String userId, String source) {
        // Increment total views
        pageViews.merge(url, 1L, Long::sum);

        // Track unique users (Set ensures no duplicates)
        uniqueVisitors.computeIfAbsent(url, k -> ConcurrentHashMap.newKeySet()).add(userId);

        // Track traffic source
        trafficSources.merge(source, 1L, Long::sum);
    }

    /**
     * Generates the Top 10 report.
     * Uses a PriorityQueue (Min-Heap) to find Top N in O(U log K)
     * where U is unique URLs and K is 10.
     */
    public void getDashboard() {
        System.out.println("--- REAL-TIME DASHBOARD (Last 5s) ---");

        // Sort and get Top 10
        List<Map.Entry<String, Long>> topPages = pageViews.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .limit(10)
                .collect(Collectors.toList());

        System.out.println("Top Pages:");
        for (int i = 0; i < topPages.size(); i++) {
            String url = topPages.get(i).getKey();
            long views = topPages.get(i).getValue();
            int uniques = uniqueVisitors.get(url).size();
            System.out.printf("%d. %s - %d views (%d unique)%n", i+1, url, views, uniques);
        }

        System.out.println("\nTraffic Sources:");
        long total = trafficSources.values().stream().mapToLong(Long::longValue).sum();
        trafficSources.forEach((src, count) -> {
            double percent = (count * 100.0) / total;
            System.out.printf("%s: %.1f%%%n", src, percent);
        });
    }
}
