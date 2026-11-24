import java.math.BigInteger;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.*;

public class IncidentAnalytics {
    public static Duration totalDowntime(List<Incident> incidents){
        Objects.requireNonNull(incidents, "List should be not null.");
        if (incidents.isEmpty()){
            return Duration.ZERO;
        }

        Duration sumDurationOfIncidents = Duration.ZERO;

        for (int i = 0; i < incidents.size(); i++){
            sumDurationOfIncidents = sumDurationOfIncidents.plus(incidents.get(i).duration());
        }

        return sumDurationOfIncidents;
    }

    public static Duration averageDowntime(List<Incident> incidents){
        Objects.requireNonNull(incidents, "List should be not null.");
        if (incidents.isEmpty()){
            return Duration.ZERO;
        }

        BigInteger nanosPerSecond = BigInteger.valueOf(1_000_000_000);
        BigInteger sumNanos = BigInteger.ZERO;

        for (int i = 0; i < incidents.size(); i++){
            Duration duration = incidents.get(i).duration();

            BigInteger seconds = BigInteger.valueOf(duration.getSeconds());
            BigInteger nanos = BigInteger.valueOf(duration.getNano());

            sumNanos = sumNanos.add(seconds.multiply(nanosPerSecond).add(nanos));
        }

        BigInteger averageNanos = sumNanos.divide(BigInteger.valueOf(incidents.size()));

        return Duration.ofSeconds(
                averageNanos.divide(nanosPerSecond).longValueExact(),
                averageNanos.remainder(nanosPerSecond).longValueExact()
        );
    }


    public static Optional<Incident> longestIncident(List<Incident> incidents){
        Objects.requireNonNull(incidents, "List should be not null.");
        if (incidents.isEmpty()){
            return Optional.empty();
        }

        Incident longIncident = incidents.get(0);

        for (int i = 1; i < incidents.size(); i++){
            if (incidents.get(i).duration().compareTo(longIncident.duration()) > 0){
                longIncident = incidents.get(i);
            } else if (incidents.get(i).duration().compareTo(longIncident.duration()) ==  0){
                if (incidents.get(i).startedAt().isBefore(longIncident.startedAt())){
                    longIncident = incidents.get(i);
                } else if (incidents.get(i).startedAt().equals(longIncident.startedAt()) && incidents.get(i).id().compareTo(longIncident.id()) < 0){
                    longIncident = incidents.get(i);
                }
            }
        }

        return Optional.of(longIncident);
    }


    public static Map<LocalDate, List<Incident>> groupByStartDate(List<Incident> incidents, ZoneId zone){
        Objects.requireNonNull(zone, "Zone should be not null");
        Objects.requireNonNull(incidents, "List should not be empty");
        Map<LocalDate, List<Incident>> groupDates = new TreeMap<>();

        for (int i = 0; i < incidents.size(); ++i){
            if (!groupDates.containsKey(incidents.get(i).startedAt().atZone(zone).toLocalDate())){
                List<Incident> list = new ArrayList<>();
                list.add(incidents.get(i));
                groupDates.put(incidents.get(i).startedAt().atZone(zone).toLocalDate(), list);
            } else {
                List<Incident> list = groupDates.get(incidents.get(i).startedAt().atZone(zone).toLocalDate());
                list.add(incidents.get(i));
            }
        }

        for (List<Incident> list : groupDates.values()){
            list.sort(Comparator.comparing(Incident::startedAt).thenComparing(Incident::id));
        }

        return groupDates;
    }
}
