package LLDExamples.ParkingLot.pricing;

import LLDExamples.ParkingLot.model.VehicleType;
import java.time.LocalDateTime;

/** Same hourly rate any time of day. Partial hours are rounded up. */
public class FlatRatePricing implements PricingStrategy {

    @Override
    public double calculateFee(VehicleType type, LocalDateTime entry, LocalDateTime exit) {
        PricingUtil.validate(entry, exit);
        long hours = PricingUtil.billableHours(entry, exit);
        return hours * rate(type);
    }

    private double rate(VehicleType type) {
        switch (type) {
            case BIKE:  return 10;
            case CAR:   return 20;
            case TRUCK: return 30;
            default: throw new IllegalArgumentException("Unknown type " + type);
        }
    }
}
