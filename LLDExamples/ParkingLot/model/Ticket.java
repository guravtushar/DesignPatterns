package LLDExamples.ParkingLot.model;

import java.time.LocalDateTime;

/** Immutable record of one parking session. */
public final class Ticket {
    private final String id;
    private final Vehicle vehicle;
    private final ParkingFloor floor;
    private final ParkingSpot spot;
    private final LocalDateTime entryTime;

    public Ticket(String id, Vehicle vehicle, ParkingFloor floor, ParkingSpot spot, LocalDateTime entryTime) {
        this.id = id;
        this.vehicle = vehicle;
        this.floor = floor;
        this.spot = spot;
        this.entryTime = entryTime;
    }

    public String getId() { return id; }
    public Vehicle getVehicle() { return vehicle; }
    public ParkingFloor getFloor() { return floor; }
    public ParkingSpot getSpot() { return spot; }
    public LocalDateTime getEntryTime() { return entryTime; }
}
