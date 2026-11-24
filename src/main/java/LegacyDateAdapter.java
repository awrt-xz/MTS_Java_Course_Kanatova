import java.time.Instant;
import java.time.ZonedDateTime;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.Objects;

public class LegacyDateAdapter {

    public static Instant toInstant(Date date){
        Objects.requireNonNull(date, "Date should not be null");
        return date.toInstant();
    }

    public static Date toDate(Instant instant){
        Objects.requireNonNull(instant, "Instant should not be null");
        return Date.from(instant);
    }

    public static ZonedDateTime toZonedDateTime(GregorianCalendar calendar){
        Objects.requireNonNull(calendar, "Calendar should not be null");
        return calendar.toZonedDateTime();
    }

    public static GregorianCalendar toGregorianCalendar(ZonedDateTime dateTime){
        Objects.requireNonNull(dateTime, "DateTime should not be null");
        return GregorianCalendar.from(dateTime);
    }
}