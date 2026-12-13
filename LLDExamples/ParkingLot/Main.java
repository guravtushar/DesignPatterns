package LLDExamples.ParkingLot;

import LLDExamples.ParkingLot.exception.ParkingException;
import LLDExamples.ParkingLot.model.*;
import LLDExamples.ParkingLot.payment.PaymentService;
import LLDExamples.ParkingLot.pricing.PeakHourPricing;
import LLDExamples.ParkingLot.service.*;

import java.time.LocalDateTime;

public class Main {
    public static void main(String[] args) throws Exception {
        ParkingLotService lot = new ParkingLotService(new PeakHourPricing(), new PaymentService());

        ParkingFloor floor1 = new ParkingFloor("F1");
        floor1.addSpot(new ParkingSpot("F1-S1", VehicleType.BIKE));
        floor1.addSpot(new ParkingSpot("F1-S2", VehicleType.CAR));
        floor1.addSpot(new ParkingSpot("F1-S3", VehicleType.TRUCK));
        lot.addFloor(floor1);

        EntryGate entry = new EntryGate("EG1", lot);
        ExitGate exit = new ExitGate("XG1", lot);

        // 1. Happy path: 7:30 -> 13:15 = 6 billable hours (7:30 off-peak, 8:30-12:30 peak)
        Ticket t = entry.enter(new Vehicle("KA01AB1234", VehicleType.CAR), LocalDateTime.of(2025, 5, 21, 7, 30));
        lot.printStatus();
        double fee = exit.exit(t.getId(), LocalDateTime.of(2025, 5, 21, 13, 15), PaymentMode.UPI);
        System.out.println("Fee = " + fee);
        lot.printStatus();

        // 2. Concurrency: two bikes race for the single bike spot, exactly one wins
        LocalDateTime now = LocalDateTime.of(2025, 5, 21, 9, 0);
        Runnable r1 = () -> tryPark(entry, "BIKE-1", now);
        Runnable r2 = () -> tryPark(entry, "BIKE-2", now);
        Thread a = new Thread(r1), b = new Thread(r2);
        a.start(); b.start(); a.join(); b.join();
    }

    private static void tryPark(EntryGate gate, String number, LocalDateTime time) {
        try {
            Ticket t = gate.enter(new Vehicle(number, VehicleType.BIKE), time);
            System.out.println(number + " parked at " + t.getSpot().getId());
        } catch (ParkingException e) {
            System.out.println(number + " -> " + e.getMessage());
        }
    }
}
