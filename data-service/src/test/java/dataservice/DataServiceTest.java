package dataservice;

import dataservice.api.DataService;
import dataservice.cache.CachePolicies;
import dataservice.cache.CachingDataServiceDecorator;
import dataservice.core.InMemoryDataService;
import dataservice.decorator.LoggingDataServiceDecorator;
import dataservice.decorator.MetricsDataServiceDecorator;
import dataservice.decorator.ValidationDataServiceDecorator;
import dataservice.event.DataEvent;
import dataservice.event.DataServiceListener;
import dataservice.event.ObservableDataServiceDecorator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.LongStream;

import static dataservice.event.DataOperation.DELETED;
import static dataservice.event.DataOperation.SAVED;
import static org.junit.jupiter.api.Assertions.*;

class DataServiceTest {
    private static final String KEY = "key";
    private static final String VALUE = "value";

    @Test
    void storageSavesReplacesAndDeletesValues() {
        DataService storage = new InMemoryDataService();
        assertEquals(Optional.empty(), storage.findDataByKey(KEY));

        storage.saveData(KEY, VALUE);
        assertEquals(Optional.of(VALUE), storage.findDataByKey(KEY));
        storage.saveData(KEY, "new");
        assertEquals(Optional.of("new"), storage.findDataByKey(KEY));

        assertTrue(storage.deleteData(KEY));
        assertEquals(Optional.empty(), storage.findDataByKey(KEY));
        assertFalse(storage.deleteData(KEY));
    }

    @Test
    void storageAndDecoratorRejectNull() {
        DataService storage = new InMemoryDataService();
        assertThrows(NullPointerException.class, () -> storage.findDataByKey(null));
        assertThrows(NullPointerException.class, () -> storage.saveData(null, VALUE));
        assertThrows(NullPointerException.class, () -> storage.saveData(KEY, null));
        assertThrows(NullPointerException.class, () -> storage.deleteData(null));
        assertThrows(NullPointerException.class, () -> new ValidationDataServiceDecorator(null));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = "   ")
    void validationRejectsInvalidInputBeforeDelegating(String invalid) {
        TestStorage storage = new TestStorage();
        DataService service = new ValidationDataServiceDecorator(storage);
        Class<? extends RuntimeException> expected =
                invalid == null ? NullPointerException.class : IllegalArgumentException.class;

        assertThrows(expected, () -> service.findDataByKey(invalid));
        assertThrows(expected, () -> service.saveData(invalid, VALUE));
        assertThrows(expected, () -> service.deleteData(invalid));
        assertThrows(expected, () -> service.saveData(KEY, invalid));
        assertEquals(0, storage.calls);
    }

    @Test
    void validationAccepts1000CharactersAndRejects1001() {
        TestStorage storage = new TestStorage();
        DataService service = new ValidationDataServiceDecorator(storage);
        String allowed = "a".repeat(1000);

        service.saveData(KEY, allowed);
        assertThrows(IllegalArgumentException.class, () -> service.saveData(KEY, allowed + "a"));
        assertEquals(1, storage.calls);
        assertEquals(Optional.of(allowed), storage.data.findDataByKey(KEY));
    }

    @Test
    void secondLookupUsesCacheFilledByFirstLookup() {
        TestStorage storage = new TestStorage();
        storage.data.saveData(KEY, VALUE);
        DataService service = new CachingDataServiceDecorator(storage, CachePolicies.presentResultsOnly());

        assertEquals(Optional.of(VALUE), service.findDataByKey(KEY));
        assertEquals(1, storage.calls);
        assertEquals(Optional.of(VALUE), service.findDataByKey(KEY));
        assertEquals(1, storage.calls);
    }

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    void missingResultIsCachedOnlyByAllResults(boolean cacheMissing) {
        TestStorage storage = new TestStorage();
        DataService service = new CachingDataServiceDecorator(storage,
                cacheMissing ? CachePolicies.allResults() : CachePolicies.presentResultsOnly());

        assertEquals(Optional.empty(), service.findDataByKey(KEY));
        assertEquals(Optional.empty(), service.findDataByKey(KEY));
        assertEquals(cacheMissing ? 1 : 2, storage.calls);
    }

    @Test
    void savingUpdatesCacheAndDeletingForcesAnotherLookup() {
        TestStorage storage = new TestStorage();
        DataService service = new CachingDataServiceDecorator(storage, CachePolicies.allResults());
        assertEquals(Optional.empty(), service.findDataByKey(KEY));

        service.saveData(KEY, VALUE);
        assertEquals(Optional.of(VALUE), service.findDataByKey(KEY));
        assertEquals(2, storage.calls);
        assertTrue(service.deleteData(KEY));
        assertEquals(Optional.empty(), service.findDataByKey(KEY));
        assertEquals(4, storage.calls);

        assertFalse(service.deleteData(KEY));
        assertEquals(Optional.empty(), service.findDataByKey(KEY));
        assertEquals(6, storage.calls);
    }

    @Test
    void failedMutationsKeepCachedValue() {
        TestStorage storage = new TestStorage();
        DataService service = new CachingDataServiceDecorator(storage, CachePolicies.allResults());
        service.saveData(KEY, VALUE);
        storage.failure = new IllegalStateException("storage failed");

        assertSame(storage.failure, assertThrows(IllegalStateException.class, () -> service.saveData(KEY, "new")));
        assertEquals(Optional.of(VALUE), service.findDataByKey(KEY));
        assertSame(storage.failure, assertThrows(IllegalStateException.class, () -> service.deleteData(KEY)));
        assertEquals(Optional.of(VALUE), service.findDataByKey(KEY));
        assertEquals(3, storage.calls);
    }

    @Test
    void loggingRecordsActualResultsAndSkipsFailedCalls() {
        TestStorage storage = new TestStorage();
        List<String> logs = new ArrayList<>();
        DataService service = new LoggingDataServiceDecorator(storage, logs::add);

        assertEquals(Optional.empty(), service.findDataByKey(KEY));
        service.saveData(KEY, VALUE);
        assertEquals(Optional.of(VALUE), service.findDataByKey(KEY));
        assertTrue(service.deleteData(KEY));
        assertFalse(service.deleteData(KEY));
        storage.failure = new IllegalStateException("storage failed");
        assertSame(storage.failure, assertThrows(IllegalStateException.class, () -> service.findDataByKey(KEY)));

        assertEquals(List.of("find key=key found=false", "save key=key", "find key=key found=true",
                "delete key=key deleted=true", "delete key=key deleted=false"), logs);
    }

    @Test
    void metricsRecordElapsedTimeOnSuccessAndFailure() {
        TestStorage storage = new TestStorage();
        List<String> metrics = new ArrayList<>();
        var times = LongStream.of(10, 15, 20, 27, 30, 39).iterator();
        DataService service = new MetricsDataServiceDecorator(storage, times::nextLong,
                (operation, elapsed) -> metrics.add(operation + " " + elapsed));

        service.saveData(KEY, VALUE);
        assertEquals(Optional.of(VALUE), service.findDataByKey(KEY));
        storage.failure = new IllegalStateException("storage failed");
        assertSame(storage.failure, assertThrows(IllegalStateException.class, () -> service.deleteData(KEY)));

        assertEquals(List.of("save 5", "find 7", "delete 9"), metrics);
        assertEquals(3, storage.calls);
        assertFalse(times.hasNext());
    }

    @Test
    void observerPublishesOnlySuccessfulChangesAndSupportsUnsubscribe() {
        TestStorage storage = new TestStorage();
        ObservableDataServiceDecorator service = new ObservableDataServiceDecorator(storage);
        List<DataEvent> events = new ArrayList<>();
        DataServiceListener listener = events::add;

        assertTrue(service.addListener(listener));
        assertFalse(service.addListener(listener));
        service.saveData(KEY, VALUE);
        assertEquals(Optional.of(VALUE), service.findDataByKey(KEY));
        assertTrue(service.deleteData(KEY));
        assertFalse(service.deleteData(KEY));
        storage.failure = new IllegalStateException("storage failed");
        assertSame(storage.failure, assertThrows(IllegalStateException.class, () -> service.saveData(KEY, VALUE)));
        storage.failure = null;
        assertTrue(service.removeListener(listener));
        assertFalse(service.removeListener(listener));
        service.saveData(KEY, VALUE);

        assertEquals(List.of(new DataEvent(SAVED, KEY, Optional.of(VALUE)),
                new DataEvent(DELETED, KEY, Optional.empty())), events);
    }

    @Test
    void observerUsesRegistrationOrderAndAppliesChangesToNextEvent() {
        ObservableDataServiceDecorator service = new ObservableDataServiceDecorator(new InMemoryDataService());
        List<String> order = new ArrayList<>();
        DataServiceListener second = event -> order.add("second");
        DataServiceListener third = event -> order.add("third");
        service.addListener(event -> {
            order.add("first");
            service.removeListener(second);
            service.addListener(third);
        });
        service.addListener(second);

        service.saveData(KEY, VALUE);
        assertTrue(service.deleteData(KEY));
        assertEquals(List.of("first", "second", "first", "third"), order);
    }

    private static final class TestStorage implements DataService {
        private final DataService data = new InMemoryDataService();
        private int calls;
        private RuntimeException failure;

        @Override
        public Optional<String> findDataByKey(String key) {
            countCall();
            return data.findDataByKey(key);
        }

        @Override
        public void saveData(String key, String value) {
            countCall();
            data.saveData(key, value);
        }

        @Override
        public boolean deleteData(String key) {
            countCall();
            return data.deleteData(key);
        }

        private void countCall() {
            calls++;
            if (failure != null) {
                throw failure;
            }
        }
    }
}
