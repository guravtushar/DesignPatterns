package LLDExamples.ParkingLot.payment;

public class CardPayment implements PaymentStrategy {
    @Override
    public boolean pay(String ticketId, double amount) {
        System.out.println("  Paid Rs." + amount + " for ticket " + ticketId + " via Card");
        return true; // a real implementation would call a gateway
    }
}
