package LLDExamples.ParkingLot.service;

import LLDExamples.ParkingLot.model.Ticket;
import LLDExamples.ParkingLot.model.Vehicle;
import java.time.LocalDateTime;

public class EntryGate {
    private final String id;
    private final ParkingLotService lot;

    public EntryGate(String id, ParkingLotService lot) {
        this.id = id;
        this.lot = lot;
    }

    public Ticket enter(Vehicle vehicle, LocalDateTime time) { return lot.park(vehicle, time); }
    public String getId() { return id; }
}
