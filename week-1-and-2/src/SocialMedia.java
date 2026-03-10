import java.util.*;

public class SocialMedia {
    // Stores taken usernames (Username -> UserID)
    private Map<String, Integer> userRegistry = new HashMap<>();
    // Tracks popularity of attempts (Username -> Count)
    private Map<String, Integer> attemptTracker = new HashMap<>();

    private static final int SUGGESTION_LIMIT = 3;

    /**
     * Checks availability in O(1) average time.
     */
    public boolean checkAvailability(String username) {
        if (userRegistry.containsKey(username)) {
            // Track the attempt if it's already taken
            attemptTracker.put(username, attemptTracker.getOrDefault(username, 0) + 1);
            return false;
        }
        return true;
    }

    /**
     * Suggests alternatives by appending numbers or symbols.
     */
    public List<String> suggestAlternatives(String username) {
        List<String> suggestions = new ArrayList<>();
        int suffix = 1;

        while (suggestions.size() < SUGGESTION_LIMIT) {
            String candidate = username + suffix;
            if (!userRegistry.containsKey(candidate)) {
                suggestions.add(candidate);
            }
            suffix++;
        }
        return suggestions;
    }

    /**
     * Returns the most "popular" unavailable username.
     */
    public String getMostAttempted() {
        return Collections.max(attemptTracker.entrySet(), Map.Entry.comparingByValue()).getKey();
    }

    // Boilerplate for adding existing users
    public void registerUser(String username, int id) {
        userRegistry.put(username, id);
    }
}
