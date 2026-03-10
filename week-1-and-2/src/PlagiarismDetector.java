import java.util.*;

public class PlagiarismDetector {
    // N-gram -> Set of Document IDs that contain it
    private final Map<String, Set<String>> ngramIndex = new HashMap<>();
    // Document ID -> Total count of n-grams in that document
    private final Map<String, Integer> documentSize = new HashMap<>();

    private static final int N = 5; // Using 5-grams

    /**
     * Indexes a new document into the system.
     */
    public void indexDocument(String docId, String content) {
        List<String> ngrams = generateNGrams(content);
        documentSize.put(docId, ngrams.size());

        for (String gram : ngrams) {
            ngramIndex.computeIfAbsent(gram, k -> new HashSet<>()).add(docId);
        }
    }

    /**
     * Analyzes a new submission against the entire database.
     */
    public void analyzeDocument(String newDocId, String content) {
        List<String> newNGrams = generateNGrams(content);
        Map<String, Integer> matchCounts = new HashMap<>();

        // O(n) check: Iterate through each n-gram of the new document once
        for (String gram : newNGrams) {
            if (ngramIndex.containsKey(gram)) {
                for (String existingDocId : ngramIndex.get(gram)) {
                    matchCounts.put(existingDocId, matchCounts.getOrDefault(existingDocId, 0) + 1);
                }
            }
        }

        reportResults(newDocId, newNGrams.size(), matchCounts);
    }

    private List<String> generateNGrams(String text) {
        String[] words = text.toLowerCase().replaceAll("[^a-z ]", "").split("\\s+");
        List<String> ngrams = new ArrayList<>();
        for (int i = 0; i <= words.length - N; i++) {
            StringBuilder sb = new StringBuilder();
            for (int j = 0; j < N; j++) {
                sb.append(words[i + j]).append(" ");
            }
            ngrams.add(sb.toString().trim());
        }
        return ngrams;
    }

    private void reportResults(String docId, int totalGrams, Map<String, Integer> matches) {
        System.out.println("Analysis for: " + docId);
        for (Map.Entry<String, Integer> entry : matches.entrySet()) {
            double similarity = (entry.getValue() * 100.0) / totalGrams;
            if (similarity > 10.0) { // Only report suspicious matches
                System.out.printf("-> Match with %s: %.1f%% similarity%s%n",
                        entry.getKey(), similarity, (similarity > 50 ? " [PLAGIARISM!]" : ""));
            }
        }
    }
}
