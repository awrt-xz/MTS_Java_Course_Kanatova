import org.junit.jupiter.api.Test;

import java.time.*;
import java.util.Date;
import java.util.GregorianCalendar;

import static org.junit.jupiter.api.Assertions.*;

class LegacyDateAdapterTest {

    @Test
    void shouldConvertDateToInstant() {
        Date date = new Date(123456789L);

        Instant result = LegacyDateAdapter.toInstant(date);

        assertEquals(Instant.ofEpochMilli(123456789L), result);
    }

    @Test
    void shouldConvertInstantToDate() {
        Instant instant = Instant.ofEpochMilli(123456789L);

        Date result = LegacyDateAdapter.toDate(instant);

        assertEquals(123456789L, result.getTime());
    }

    @Test
    void shouldPreserveInstantDuringRoundTrip() {
        Instant original = Instant.parse("2024-03-30T12:00:00.123Z");

        Date date = LegacyDateAdapter.toDate(original);
        Instant restored = LegacyDateAdapter.toInstant(date);

        assertEquals(original, restored);
    }

    @Test
    void shouldPreserveDateDuringRoundTrip() {
        Date original = new Date(123456789L);

        Instant instant = LegacyDateAdapter.toInstant(original);
        Date restored = LegacyDateAdapter.toDate(instant);

        assertEquals(original, restored);
    }

    @Test
    void shouldPreserveCalendarInstantAndZone() {
        ZonedDateTime original = ZonedDateTime.of(
                2024, 3, 30, 12, 0, 0, 0,
                ZoneId.of("Europe/Berlin")
        );

        GregorianCalendar calendar =
                LegacyDateAdapter.toGregorianCalendar(original);

        assertEquals(original.toInstant(), calendar.toInstant());
        assertEquals(original.getZone(), calendar.getTimeZone().toZoneId());

        ZonedDateTime restored =
                LegacyDateAdapter.toZonedDateTime(calendar);

        assertEquals(original.toInstant(), restored.toInstant());
        assertEquals(original.getZone(), restored.getZone());
    }
}