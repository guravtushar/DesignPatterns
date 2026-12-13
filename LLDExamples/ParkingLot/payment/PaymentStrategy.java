package LLDExamples.ParkingLot.payment;

public interface PaymentStrategy {
    /** @return true if the payment succeeded */
    boolean pay(String ticketId, double amount);
}
