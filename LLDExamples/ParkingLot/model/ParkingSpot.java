package LLDExamples.ParkingLot.model;

import java.util.concurrent.atomic.AtomicBoolean;

public class ParkingSpot {
    private final String id;
    private final VehicleType type;
    private final AtomicBoolean occupied = new AtomicBoolean(false);

    public ParkingSpot(String id, VehicleType type) {
        this.id = id;
        this.type = type;
    }

    /** Atomic check-and-set: of two racing threads, exactly one wins the spot. */
    public boolean tryOccupy() { return occupied.compareAndSet(false, true); }

    public void vacate() { occupied.set(false); }

    public boolean isOccupied() { return occupied.get(); }
    public String getId() { return id; }
    public VehicleType getType() { return type; }
}
