package LLDExamples.ParkingLot.payment;

import LLDExamples.ParkingLot.model.PaymentMode;
import java.util.EnumMap;
import java.util.Map;

/** Picks the right PaymentStrategy for a mode (replaces a separate factory class). */
public class PaymentService {
    private final Map<PaymentMode, PaymentStrategy> strategies = new EnumMap<>(PaymentMode.class);

    public PaymentService() {
        strategies.put(PaymentMode.CASH, new CashPayment());
        strategies.put(PaymentMode.UPI, new UpiPayment());
        strategies.put(PaymentMode.CARD, new CardPayment());
    }

    public boolean pay(PaymentMode mode, String ticketId, double amount) {
        return strategies.get(mode).pay(ticketId, amount);
    }
}
