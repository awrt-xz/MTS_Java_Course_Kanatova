import java.time.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class MaintenanceScheduler {
    private final Clock clock;

    public MaintenanceScheduler(Clock clock) {
        this.clock = Objects.requireNonNull(clock, "Clock must not be null");
    }

    public MaintenanceWindow nextWindow(
            LocalDate date,
            LocalTime localStart,
            Duration duration,
            ZoneId zone,
            OverlapPolicy policy) {

        Objects.requireNonNull(date, "Date must not be null");
        Objects.requireNonNull(localStart, "Time must not be null");
        Objects.requireNonNull(duration, "Duration must not be null");
        Objects.requireNonNull(zone, "Zone must not be null");
        Objects.requireNonNull(policy, "Policy must not be null");

        if (duration.isNegative() || duration.isZero()) {
            throw new IllegalArgumentException("Duration must be positive");
        }

        LocalDateTime localDateTime = LocalDateTime.of(date, localStart);

        List<ZoneOffset> offsets = zone.getRules().getValidOffsets(localDateTime);

        if (offsets.isEmpty()) {
            throw new DateTimeException("Local time does not exist");
        }

        ZonedDateTime zonedDateTime = localDateTime.atZone(zone);

        if (offsets.size() == 2) {
            if (policy == OverlapPolicy.EARLIER) {
                zonedDateTime = zonedDateTime.withEarlierOffsetAtOverlap();
            } else {
                zonedDateTime = zonedDateTime.withLaterOffsetAtOverlap();
            }
        }

        Instant start = zonedDateTime.toInstant();
        Instant end = start.plus(duration);

        return new MaintenanceWindow(start, end);
    }

    public List<MaintenanceWindow> upcomingWindows(
            int days,
            LocalTime localStart,
            Duration duration,
            ZoneId zone,
            OverlapPolicy policy) {

        Objects.requireNonNull(localStart, "Time must not be null");
        Objects.requireNonNull(duration, "Duration must not be null");
        Objects.requireNonNull(zone, "Zone must not be null");
        Objects.requireNonNull(policy, "Policy must not be null");

        if (days < 0) {
            throw new IllegalArgumentException("Days must not be negative");
        }

        if (duration.isNegative() || duration.isZero()) {
            throw new IllegalArgumentException("Duration must be positive");
        }

        List<MaintenanceWindow> windows = new ArrayList<>();

        LocalDate date = LocalDate.now(clock.withZone(zone));

        for (int i = 0; i < days; i++) {
            windows.add(
                    nextWindow(date.plusDays(i), localStart, duration, zone, policy)
            );
        }

        return windows;
    }
}