import org.junit.jupiter.api.Test;

import java.time.*;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class MaintenanceSchedulerTest {

    private final ZoneId zone = ZoneId.of("Europe/Berlin");

    private final Clock clock = Clock.fixed(
            Instant.parse("2024-03-30T00:00:00Z"),
            ZoneOffset.UTC
    );

    private final MaintenanceScheduler scheduler =
            new MaintenanceScheduler(clock);

    @Test
    void shouldCreateWindow() {
        MaintenanceWindow window = scheduler.nextWindow(
                LocalDate.of(2024, 3, 30),
                LocalTime.of(3, 30),
                Duration.ofMinutes(30),
                zone,
                OverlapPolicy.EARLIER
        );

        assertEquals(
                Instant.parse("2024-03-30T02:30:00Z"),
                window.start()
        );

        assertEquals(
                Instant.parse("2024-03-30T03:00:00Z"),
                window.end()
        );

        assertEquals(Duration.ofMinutes(30), window.duration());
    }

    @Test
    void shouldRejectGap() {
        assertThrows(DateTimeException.class, () ->
                scheduler.nextWindow(
                        LocalDate.of(2024, 3, 31),
                        LocalTime.of(2, 30),
                        Duration.ofMinutes(30),
                        zone,
                        OverlapPolicy.EARLIER
                )
        );
    }

    @Test
    void shouldHandleOverlap() {
        MaintenanceWindow earlier = scheduler.nextWindow(
                LocalDate.of(2024, 10, 27),
                LocalTime.of(2, 30),
                Duration.ofMinutes(30),
                zone,
                OverlapPolicy.EARLIER
        );

        MaintenanceWindow later = scheduler.nextWindow(
                LocalDate.of(2024, 10, 27),
                LocalTime.of(2, 30),
                Duration.ofMinutes(30),
                zone,
                OverlapPolicy.LATER
        );

        assertEquals(
                ZoneOffset.ofHours(2),
                earlier.start().atZone(zone).getOffset()
        );

        assertEquals(
                ZoneOffset.ofHours(1),
                later.start().atZone(zone).getOffset()
        );

        assertEquals(
                Duration.ofHours(1),
                Duration.between(earlier.start(), later.start())
        );
    }

    @Test
    void shouldCreateDailyWindowsAcrossDst() {
        List<MaintenanceWindow> windows = scheduler.upcomingWindows(
                2,
                LocalTime.of(3, 30),
                Duration.ofMinutes(30),
                zone,
                OverlapPolicy.EARLIER
        );

        assertEquals(2, windows.size());

        assertEquals(
                LocalTime.of(3, 30),
                windows.get(0).start().atZone(zone).toLocalTime()
        );

        assertEquals(
                LocalTime.of(3, 30),
                windows.get(1).start().atZone(zone).toLocalTime()
        );

        assertEquals(
                Duration.ofHours(23),
                Duration.between(
                        windows.get(0).start(),
                        windows.get(1).start()
                )
        );

        assertEquals(
                LocalDate.of(2024, 3, 30),
                windows.get(0).start().atZone(zone).toLocalDate()
        );

        assertEquals(
                LocalDate.of(2024, 3, 31),
                windows.get(1).start().atZone(zone).toLocalDate()
        );

        assertEquals(Duration.ofMinutes(30), windows.get(0).duration());
        assertEquals(Duration.ofMinutes(30), windows.get(1).duration());
    }

    @Test
    void shouldReturnSameResultWithFixedClock() {
        List<MaintenanceWindow> first = scheduler.upcomingWindows(
                2, LocalTime.of(3, 30),
                Duration.ofMinutes(30), zone, OverlapPolicy.EARLIER
        );

        List<MaintenanceWindow> second = scheduler.upcomingWindows(
                2, LocalTime.of(3, 30),
                Duration.ofMinutes(30), zone, OverlapPolicy.EARLIER
        );

        assertEquals(first, second);
    }

    @Test
    void shouldRejectZeroDuration() {
        assertThrows(IllegalArgumentException.class, () ->
                scheduler.nextWindow(
                        LocalDate.of(2024, 3, 30),
                        LocalTime.of(3, 30),
                        Duration.ZERO,
                        zone,
                        OverlapPolicy.EARLIER
                )
        );
    }

    @Test
    void shouldRejectNegativeDuration() {
        assertThrows(IllegalArgumentException.class, () ->
                scheduler.nextWindow(
                        LocalDate.of(2024, 3, 30),
                        LocalTime.of(3, 30),
                        Duration.ofMinutes(-30),
                        zone,
                        OverlapPolicy.EARLIER
                )
        );
    }

    @Test
    void shouldReturnEmptyListForZeroDays() {
        assertTrue(scheduler.upcomingWindows(
                0, LocalTime.of(3, 30),
                Duration.ofMinutes(30), zone, OverlapPolicy.EARLIER
        ).isEmpty());
    }

    @Test
    void shouldRejectNegativeDays() {
        assertThrows(IllegalArgumentException.class, () ->
                scheduler.upcomingWindows(
                        -1, LocalTime.of(3, 30),
                        Duration.ofMinutes(30), zone, OverlapPolicy.EARLIER
                )
        );
    }

    @Test
    void shouldPreservePhysicalDurationAcrossDst() {
        MaintenanceWindow window = scheduler.nextWindow(
                LocalDate.of(2024, 3, 31),
                LocalTime.of(1, 30),
                Duration.ofHours(1),
                zone,
                OverlapPolicy.EARLIER
        );

        assertEquals(Duration.ofHours(1), window.duration());

        assertEquals(
                LocalTime.of(3, 30),
                window.end().atZone(zone).toLocalTime()
        );
    }
}