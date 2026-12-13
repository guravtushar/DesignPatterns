package LLDExamples.ParkingLot.pricing;

import LLDExamples.ParkingLot.model.VehicleType;
import java.time.LocalDateTime;

public interface PricingStrategy {
    double calculateFee(VehicleType type, LocalDateTime entry, LocalDateTime exit);
}
