import java.time.Duration;
import java.time.Instant;
import java.util.Objects;

public record Incident(String id, String service, Instant startedAt, Instant resolvedAt) {
    public Incident{
        Objects.requireNonNull(id, "Id must not be null");
        Objects.requireNonNull(service, "Service must not be null");
        Objects.requireNonNull(startedAt, "Start point of duration must not be null");
        Objects.requireNonNull(resolvedAt, "Finish point of duration must not be null");

        if (id.isBlank()){
            throw new IllegalArgumentException("Id should consist of minimum one symbol.");
        }

        if (service.isBlank()){
            throw new IllegalArgumentException("Service should consist of minimum one symbol.");
        }

        if (startedAt.isAfter(resolvedAt)){
            throw new IllegalArgumentException("Start point should be less than finish point or be equal to it.");
        }
    }

    public Duration duration(){
        return Duration.between(startedAt, resolvedAt);
    }
}
