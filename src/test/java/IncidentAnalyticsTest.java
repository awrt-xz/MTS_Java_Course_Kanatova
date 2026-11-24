import org.junit.jupiter.api.Test;

import java.time.*;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class IncidentAnalyticsTest {

    private final Instant start = Instant.parse("2024-01-01T00:00:00Z");

    @Test
    void shouldCalculateTotalDowntime() {
        Incident first = new Incident(
                "A", "billing", start, start.plusSeconds(10)
        );

        Incident second = new Incident(
                "B", "billing", start, start.plusSeconds(20)
        );

        assertEquals(
                Duration.ofSeconds(30),
                IncidentAnalytics.totalDowntime(List.of(first, second))
        );
    }

    @Test
    void shouldRoundAverageDown() {
        Incident first = new Incident(
                "A", "billing", start, start.plusNanos(2)
        );

        Incident second = new Incident(
                "B", "billing", start, start.plusNanos(3)
        );

        assertEquals(
                Duration.ofNanos(2),
                IncidentAnalytics.averageDowntime(List.of(first, second))
        );
    }

    @Test
    void shouldCalculateAverageWithoutOverflow() {
        Incident incident = new Incident(
                "A", "billing", Instant.MIN, Instant.MAX
        );

        List<Incident> incidents = Collections.nCopies(200, incident);

        assertEquals(
                incident.duration(),
                IncidentAnalytics.averageDowntime(incidents)
        );
    }

    @Test
    void shouldFindLongestIncident() {
        Incident first = new Incident(
                "A", "billing", start, start.plusSeconds(10)
        );

        Incident second = new Incident(
                "B", "billing", start, start.plusSeconds(20)
        );

        assertEquals(
                Optional.of(second),
                IncidentAnalytics.longestIncident(List.of(first, second))
        );
    }

    @Test
    void shouldChooseEarlierIncidentWhenDurationsAreEqual() {
        Incident first = new Incident(
                "A", "billing", start.plusSeconds(10), start.plusSeconds(20)
        );

        Incident second = new Incident(
                "B", "billing", start, start.plusSeconds(10)
        );

        assertEquals(
                Optional.of(second),
                IncidentAnalytics.longestIncident(List.of(first, second))
        );
    }

    @Test
    void shouldChooseSmallerIdWhenStartAndDurationAreEqual() {
        Incident first = new Incident(
                "B", "billing", start, start.plusSeconds(10)
        );

        Incident second = new Incident(
                "A", "billing", start, start.plusSeconds(10)
        );

        assertEquals(
                Optional.of(second),
                IncidentAnalytics.longestIncident(List.of(first, second))
        );
    }

    @Test
    void shouldHandleEmptyList() {
        assertEquals(
                Duration.ZERO,
                IncidentAnalytics.totalDowntime(List.of())
        );

        assertEquals(
                Duration.ZERO,
                IncidentAnalytics.averageDowntime(List.of())
        );

        assertEquals(
                Optional.empty(),
                IncidentAnalytics.longestIncident(List.of())
        );

        assertTrue(
                IncidentAnalytics.groupByStartDate(
                        List.of(), ZoneOffset.UTC
                ).isEmpty()
        );
    }

    @Test
    void shouldGroupByLocalDate() {
        Instant time = Instant.parse("2024-03-30T23:30:00Z");

        Incident incident = new Incident(
                "A", "billing", time, time.plusSeconds(60)
        );

        Map<LocalDate, List<Incident>> result =
                IncidentAnalytics.groupByStartDate(
                        List.of(incident),
                        ZoneId.of("Europe/Berlin")
                );

        assertEquals(
                Map.of(LocalDate.of(2024, 3, 31), List.of(incident)),
                result
        );
    }

    @Test
    void shouldSortIncidentsInsideGroup() {
        Incident first = new Incident(
                "C", "billing", start.plusSeconds(10), start.plusSeconds(20)
        );

        Incident second = new Incident(
                "B", "billing", start, start.plusSeconds(10)
        );

        Incident third = new Incident(
                "A", "billing", start, start.plusSeconds(10)
        );

        List<Incident> incidents = List.of(first, second, third);

        Map<LocalDate, List<Incident>> result =
                IncidentAnalytics.groupByStartDate(
                        incidents, ZoneOffset.UTC
                );

        assertEquals(
                List.of(third, second, first),
                result.get(LocalDate.of(2024, 1, 1))
        );
    }

    @Test
    void shouldNotModifyInputList() {
        Incident first = new Incident(
                "B", "billing", start.plusSeconds(10), start.plusSeconds(20)
        );

        Incident second = new Incident(
                "A", "billing", start, start.plusSeconds(10)
        );

        List<Incident> incidents = new ArrayList<>(List.of(first, second));
        List<Incident> original = new ArrayList<>(incidents);

        IncidentAnalytics.totalDowntime(incidents);
        IncidentAnalytics.averageDowntime(incidents);
        IncidentAnalytics.longestIncident(incidents);
        IncidentAnalytics.groupByStartDate(incidents, ZoneOffset.UTC);

        assertEquals(original, incidents);
    }
}