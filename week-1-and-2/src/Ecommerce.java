import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

public class Ecommerce {
    // ProductID -> Current Stock (Atomic for thread-safety)
    private final ConcurrentHashMap<String, AtomicInteger> inventory = new ConcurrentHashMap<>();

    // ProductID -> Waiting List (LinkedHashSet maintains FIFO order and uniqueness)
    private final ConcurrentHashMap<String, LinkedHashSet<Integer>> waitingLists = new ConcurrentHashMap<>();

    /**
     * Initializes stock for a product.
     */
    public void addStock(String productId, int count) {
        inventory.put(productId, new AtomicInteger(count));
        waitingLists.put(productId, new LinkedHashSet<>());
    }

    /**
     * O(1) Check: Instant visibility for the user.
     */
    public int checkStock(String productId) {
        AtomicInteger stock = inventory.get(productId);
        return (stock != null) ? stock.get() : 0;
    }

    /**
     * Handles the purchase logic safely under high concurrency.
     */
    public String purchaseItem(String productId, int userId) {
        AtomicInteger stock = inventory.get(productId);

        if (stock == null) return "Product not found";

        // Try to decrement only if stock > 0 (Atomic check-and-set)
        while (true) {
            int currentStock = stock.get();
            if (currentStock <= 0) {
                addToWaitingList(productId, userId);
                return "Sold out. Added to waiting list at position #" + getWaitingPosition(productId, userId);
            }

            // Atomic Compare-And-Swap (CAS) ensures only one thread succeeds per decrement
            if (stock.compareAndSet(currentStock, currentStock - 1)) {
                return "Success! " + (currentStock - 1) + " units remaining.";
            }
        }
    }

    private synchronized void addToWaitingList(String productId, int userId) {
        waitingLists.get(productId).add(userId);
    }

    private int getWaitingPosition(String productId, int userId) {
        int pos = 1;
        for (int id : waitingLists.get(productId)) {
            if (id == userId) return pos;
            pos++;
        }
        return pos;
    }
}
