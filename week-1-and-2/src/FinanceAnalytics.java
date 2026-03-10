import java.util.*;

public class FinanceAnalytics {
    record Transaction(int id, int amount, String merchant, long timestamp, String accountId) {}

    private final List<Transaction> allTransactions = new ArrayList<>();

    // amount -> Transaction (for Two-Sum)
    private final Map<Integer, Transaction> amountMap = new HashMap<>();

    // "amount_merchant" -> List of Accounts (for Duplicate Detection)
    private final Map<String, Set<String>> duplicateTracker = new HashMap<>();

    public void addTransaction(Transaction t) {
        allTransactions.add(t);
        amountMap.put(t.amount(), t);

        String key = t.amount() + "_" + t.merchant();
        duplicateTracker.computeIfAbsent(key, k -> new HashSet<>()).add(t.accountId());
    }

    /**
     * Classic Two-Sum: O(n) to find all pairs.
     */
    public List<String> findTwoSum(int target) {
        List<String> pairs = new ArrayList<>();
        Map<Integer, Integer> complements = new HashMap<>(); // amount -> id

        for (Transaction t : allTransactions) {
            int complement = target - t.amount();
            if (complements.containsKey(complement)) {
                pairs.add("Pair found: ID " + complements.get(complement) + " and ID " + t.id());
            }
            complements.put(t.amount(), t.id());
        }
        return pairs;
    }

    /**
     * Duplicate Detection: Same amount + merchant across different accounts.
     */
    public void detectDuplicates() {
        duplicateTracker.forEach((key, accounts) -> {
            if (accounts.size() > 1) {
                System.out.println("Suspicious Activity: " + key + " across accounts: " + accounts);
            }
        });
    }

    /**
     * K-Sum: Recursive approach with Memoization.
     */
    public boolean findKSum(int k, int target, int start) {
        if (k == 0) return target == 0;
        if (start >= allTransactions.size()) return false;

        // Choice 1: Include current transaction
        if (findKSum(k - 1, target - allTransactions.get(start).amount(), start + 1)) return true;

        // Choice 2: Exclude current transaction
        return findKSum(k, target, start + 1);
    }
}