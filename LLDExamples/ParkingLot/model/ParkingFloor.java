package LLDExamples.ParkingLot.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

public class ParkingFloor {
    private final String id;
    private final List<ParkingSpot> spots = new ArrayList<>();

    public ParkingFloor(String id) { this.id = id; }

    /** Spots are configured up-front, before the lot opens (not thread-safe by design). */
    public void addSpot(ParkingSpot spot) { spots.add(spot); }

    /** Finds a free spot of the right type and reserves it. */
    public Optional<ParkingSpot> reserveSpot(VehicleType type) {
        for (ParkingSpot spot : spots) {
            if (spot.getType() == type && spot.tryOccupy()) {
                return Optional.of(spot);
            }
        }
        return Optional.empty();
    }

    public String getId() { return id; }
    public List<ParkingSpot> getSpots() { return Collections.unmodifiableList(spots); }
}
