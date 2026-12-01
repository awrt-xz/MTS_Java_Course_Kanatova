package dataservice;

import dataservice.api.DataService;
import dataservice.event.DataEvent;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.LongStream;

import static dataservice.event.DataOperation.DELETED;
import static dataservice.event.DataOperation.SAVED;
import static org.junit.jupiter.api.Assertions.*;

class DataServiceIntegrationTest {
    private final List<String> logs = new ArrayList<>();
    private final List<String> metrics = new ArrayList<>();
    private final List<DataEvent> events = new ArrayList<>();
    private final DataService service = DataServiceAssembly.create(
            LongStream.iterate(0, time -> time + 5).iterator()::nextLong,
            (operation, elapsed) -> metrics.add(operation + " " + elapsed),
            logs::add, events::add);

    @Test
    void validSaveProducesOneLogMetricAndEvent() {
        service.saveData("key", "value");

        assertEquals(List.of("save key=key"), logs);
        assertEquals(List.of("save 5"), metrics);
        assertEquals(List.of(new DataEvent(SAVED, "key", Optional.of("value"))), events);
        assertEquals(Optional.of("value"), service.findDataByKey("key"));
    }

    @Test
    void invalidSaveProducesNoLogMetricOrEvent() {
        assertThrows(IllegalArgumentException.class, () -> service.saveData("key", " "));

        assertTrue(logs.isEmpty());
        assertTrue(metrics.isEmpty());
        assertTrue(events.isEmpty());
    }

    @Test
    void successfulDeleteClearsCacheAndPublishesEvent() {
        service.saveData("key", "value");
        assertEquals(Optional.of("value"), service.findDataByKey("key"));
        events.clear();

        assertTrue(service.deleteData("key"));
        assertEquals(Optional.empty(), service.findDataByKey("key"));
        assertEquals(List.of(new DataEvent(DELETED, "key", Optional.empty())), events);
    }
}
