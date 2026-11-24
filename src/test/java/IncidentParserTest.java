import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;
import java.time.format.DateTimeParseException;

import static org.junit.jupiter.api.Assertions.*;

class IncidentParserTest {

    private final IncidentParser parser = new IncidentParser();

    @Test
    void shouldParseValidIncident() {
        Incident incident = parser.parse(
                "INC-1;billing;2024-03-30T22:30:00Z;2024-03-31T01:00:00Z"
        );

        assertEquals("INC-1", incident.id());
        assertEquals("billing", incident.service());
        assertEquals(Instant.parse("2024-03-30T22:30:00Z"), incident.startedAt());
        assertEquals(Instant.parse("2024-03-31T01:00:00Z"), incident.resolvedAt());
        assertEquals(Duration.ofMinutes(150), incident.duration());
    }

    @Test
    void shouldRejectInvalidTimestamp() {
        assertThrows(DateTimeParseException.class, () ->
                parser.parse("INC-1;billing;invalid;2024-03-31T01:00:00Z"));
    }

    @Test
    void shouldRejectEmptyId() {
        assertThrows(IllegalArgumentException.class, () ->
                parser.parse(";billing;2024-03-30T22:30:00Z;2024-03-31T01:00:00Z"));
    }

    @Test
    void shouldRejectEndBeforeStart() {
        assertThrows(IllegalArgumentException.class, () ->
                parser.parse("INC-1;billing;2024-03-31T01:00:00Z;2024-03-30T22:30:00Z"));
    }

    @Test
    void shouldRejectExtraField() {
        assertThrows(IllegalArgumentException.class, () ->
                parser.parse("INC-1;billing;2024-03-30T22:30:00Z;2024-03-31T01:00:00Z;"));
    }

    @Test
    void shouldRejectMissingField() {
        assertThrows(IllegalArgumentException.class, () ->
                parser.parse("INC-1;billing;2024-03-30T22:30:00Z"));
    }

    @Test
    void shouldAllowZeroDuration() {
        Incident incident = parser.parse(
                "INC-1;billing;2024-03-30T22:30:00Z;2024-03-30T22:30:00Z"
        );

        assertEquals(Duration.ZERO, incident.duration());
    }
}