import java.util.*;

public class AutocompleteSystem {
    class TrieNode {
        // Map character to next node for O(1) child access
        Map<Character, TrieNode> children = new HashMap<>();
        // Cache Top 10 queries for this prefix to avoid traversing the whole subtree
        List<String> topSuggestions = new ArrayList<>();
    }

    private final TrieNode root = new TrieNode();
    private final Map<String, Integer> globalFrequency = new HashMap<>();
    private static final int TOP_K = 10;

    /**
     * Updates query frequency and re-ranks the Trie branches.
     */
    public void updateFrequency(String query) {
        globalFrequency.put(query, globalFrequency.getOrDefault(query, 0) + 1);
        TrieNode current = root;

        for (char c : query.toCharArray()) {
            current = current.children.computeIfAbsent(c, k -> new TrieNode());
            updateTopSuggestions(current, query);
        }
    }

    private void updateTopSuggestions(TrieNode node, String query) {
        if (!node.topSuggestions.contains(query)) {
            node.topSuggestions.add(query);
        }

        // Sort based on global frequency and keep only Top 10
        node.topSuggestions.sort((a, b) ->
                globalFrequency.get(b).compareTo(globalFrequency.get(a)));

        if (node.topSuggestions.size() > TOP_K) {
            node.topSuggestions.remove(TOP_K);
        }
    }

    /**
     * O(L) Search: Returns top 10 suggestions in <1ms.
     */
    public List<String> search(String prefix) {
        TrieNode current = root;
        for (char c : prefix.toCharArray()) {
            current = current.children.get(c);
            if (current == null) return Collections.emptyList();
        }
        return current.topSuggestions;
    }
}
