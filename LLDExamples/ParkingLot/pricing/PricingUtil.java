package LLDExamples.ParkingLot.pricing;

import java.time.Duration;
import java.time.LocalDateTime;

final class PricingUtil {
    private PricingUtil() { }

    static void validate(LocalDateTime entry, LocalDateTime exit) {
        if (exit.isBefore(entry)) {
            throw new IllegalArgumentException("Exit time is before entry time");
        }
    }

    /** Minutes rounded up to whole hours; minimum 1 hour. */
    static long billableHours(LocalDateTime entry, LocalDateTime exit) {
        long minutes = Duration.between(entry, exit).toMinutes();
        return Math.max(1, (minutes + 59) / 60);
    }
}
