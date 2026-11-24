import java.time.Instant;
import java.util.Objects;

public class IncidentParser {
    public Incident parse(String line){
        Objects.requireNonNull(line, "Line should not be null.");
        String[] parts = line.split(";", -1);
        if (parts.length != 4){
            throw new IllegalArgumentException("Line should have 4 fields");
        }
        return new Incident(parts[0], parts[1], Instant.parse(parts[2]), Instant.parse(parts[3]));
    }
}
