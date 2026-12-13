package LLDExamples.ParkingLot.pricing;

import LLDExamples.ParkingLot.model.VehicleType;
import java.time.LocalDateTime;
import java.time.LocalTime;

/** Each billed hour is charged at the peak (08:00-17:00) or off-peak rate depending on when it starts. */
public class PeakHourPricing implements PricingStrategy {
    private static final LocalTime PEAK_START = LocalTime.of(8, 0);
    private static final LocalTime PEAK_END = LocalTime.of(17, 0);

    @Override
    public double calculateFee(VehicleType type, LocalDateTime entry, LocalDateTime exit) {
        PricingUtil.validate(entry, exit);
        long hours = PricingUtil.billableHours(entry, exit);

        double total = 0;
        LocalDateTime hourStart = entry;
        for (long i = 0; i < hours; i++) {
            total += isPeak(hourStart.toLocalTime()) ? peakRate(type) : offPeakRate(type);
            hourStart = hourStart.plusHours(1);
        }
        return total;
    }

    private boolean isPeak(LocalTime t) {
        return !t.isBefore(PEAK_START) && t.isBefore(PEAK_END);
    }

    private double peakRate(VehicleType type) {
        switch (type) {
            case BIKE:  return 15;
            case CAR:   return 30;
            case TRUCK: return 50;
            default: throw new IllegalArgumentException("Unknown type " + type);
        }
    }

    private double offPeakRate(VehicleType type) {
        switch (type) {
            case BIKE:  return 10;
            case CAR:   return 20;
            case TRUCK: return 30;
            default: throw new IllegalArgumentException("Unknown type " + type);
        }
    }
}
