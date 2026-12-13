package LLDExamples.ParkingLot.service;

import LLDExamples.ParkingLot.model.PaymentMode;
import java.time.LocalDateTime;

public class ExitGate {
    private final String id;
    private final ParkingLotService lot;

    public ExitGate(String id, ParkingLotService lot) {
        this.id = id;
        this.lot = lot;
    }

    public double exit(String ticketId, LocalDateTime time, PaymentMode mode) { return lot.unpark(ticketId, time, mode); }
    public String getId() { return id; }
}
