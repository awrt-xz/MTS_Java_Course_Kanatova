import java.time.Duration;
import java.time.Instant;
import java.util.Objects;

public record MaintenanceWindow(Instant start, Instant end) {
    public MaintenanceWindow{
        Objects.requireNonNull(start, "Value should be not null");
        Objects.requireNonNull(end, "Value should be not null");

        if (start.isAfter(end)){
            throw new IllegalArgumentException("Start point should be before end point");
        }
    }

    public Duration duration(){
        return Duration.between(start, end);
    }
}
