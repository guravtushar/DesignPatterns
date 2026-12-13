package LLDExamples.ParkingLot.service;

import LLDExamples.ParkingLot.exception.ParkingException;
import LLDExamples.ParkingLot.model.*;
import LLDExamples.ParkingLot.payment.PaymentService;
import LLDExamples.ParkingLot.pricing.PricingStrategy;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Facade / orchestrator. Dependencies are injected (no Singleton) so it is easy to test
 * and to run multiple lots.
 */
public class ParkingLotService {
    private final List<ParkingFloor> floors = new ArrayList<>();
    private final Map<String, Ticket> activeTickets = new ConcurrentHashMap<>();
    private final PricingStrategy pricing;
    private final PaymentService payments;

    public ParkingLotService(PricingStrategy pricing, PaymentService payments) {
        this.pricing = pricing;
        this.payments = payments;
    }

    public void addFloor(ParkingFloor floor) { floors.add(floor); }

    public Ticket park(Vehicle vehicle, LocalDateTime entryTime) {
        for (ParkingFloor floor : floors) {
            Optional<ParkingSpot> spot = floor.reserveSpot(vehicle.getType());
            if (spot.isPresent()) {
                Ticket ticket = new Ticket(UUID.randomUUID().toString(), vehicle, floor, spot.get(), entryTime);
                activeTickets.put(ticket.getId(), ticket);
                return ticket;
            }
        }
        throw new ParkingException("No free spot for " + vehicle);
    }

    /** @return the fee charged */
    public double unpark(String ticketId, LocalDateTime exitTime, PaymentMode mode) {
        Ticket ticket = activeTickets.get(ticketId);
        if (ticket == null) {
            throw new ParkingException("Invalid or already used ticket: " + ticketId);
        }

        double fee = pricing.calculateFee(ticket.getVehicle().getType(), ticket.getEntryTime(), exitTime);

        if (!payments.pay(mode, ticketId, fee)) {
            throw new ParkingException("Payment failed, vehicle cannot exit");
        }

        // remove() is atomic: only the caller that removes the ticket frees the spot
        if (activeTickets.remove(ticketId) != null) {
            ticket.getSpot().vacate();
        }
        return fee;
    }

    public void printStatus() {
        for (ParkingFloor floor : floors) {
            System.out.println("Floor " + floor.getId());
            for (ParkingSpot s : floor.getSpots()) {
                System.out.println("  " + s.getId() + " [" + s.getType() + "] " + (s.isOccupied() ? "OCCUPIED" : "free"));
            }
        }
    }
}
