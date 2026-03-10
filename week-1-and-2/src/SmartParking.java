import java.time.Duration;
import java.time.LocalDateTime;

public class SmartParking {
    enum Status { EMPTY, OCCUPIED, DELETED }

    private static class Spot {
        String licensePlate;
        LocalDateTime entryTime;
        Status status = Status.EMPTY;
    }

    private final Spot[] lot;
    private final int capacity;
    private int occupiedCount = 0;
    private int totalProbes = 0;

    public SmartParking(int size) {
        this.capacity = size;
        this.lot = new Spot[size];
        for (int i = 0; i < size; i++) lot[i] = new Spot();
    }

    private int hash(String licensePlate) {
        return Math.abs(licensePlate.hashCode()) % capacity;
    }

    /**
     * Finds a spot using Linear Probing: O(1) average, O(n) worst case.
     */
    public String parkVehicle(String licensePlate) {
        if (occupiedCount >= capacity) return "Lot Full";

        int preferredSpot = hash(licensePlate);
        int currentSpot = preferredSpot;
        int probes = 0;

        // Linear Probing: look for EMPTY or DELETED (lazy deletion)
        while (lot[currentSpot].status == Status.OCCUPIED) {
            currentSpot = (currentSpot + 1) % capacity;
            probes++;
            if (probes == capacity) return "No spot found";
        }

        // Assign spot
        lot[currentSpot].licensePlate = licensePlate;
        lot[currentSpot].entryTime = LocalDateTime.now();
        lot[currentSpot].status = Status.OCCUPIED;

        occupiedCount++;
        totalProbes += probes;

        return String.format("Assigned spot #%d (%d probes)", currentSpot, probes);
    }

    /**
     * Removes vehicle and calculates fee.
     */
    public String exitVehicle(String licensePlate) {
        int spotIndex = findVehicle(licensePlate);
        if (spotIndex == -1) return "Vehicle not found";

        Spot spot = lot[spotIndex];
        Duration duration = Duration.between(spot.entryTime, LocalDateTime.now());
        double fee = Math.max(5.0, duration.toHours() * 5.0); // $5/hr, min $5

        spot.status = Status.DELETED; // Mark as DELETED to keep probe chains intact
        spot.licensePlate = null;
        occupiedCount--;

        return String.format("Spot #%d freed. Fee: $%.2f", spotIndex, fee);
    }

    private int findVehicle(String licensePlate) {
        int startSpot = hash(licensePlate);
        int current = startSpot;

        do {
            if (lot[current].status == Status.EMPTY) return -1;
            if (lot[current].status == Status.OCCUPIED &&
                    licensePlate.equals(lot[current].licensePlate)) return current;

            current = (current + 1) % capacity;
        } while (current != startSpot);

        return -1;
    }
}
