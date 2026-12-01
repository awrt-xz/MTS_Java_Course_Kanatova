package dataservice.core;

import dataservice.api.DataService;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

public final class InMemoryDataService implements DataService {
    private final Map<String, String> data = new HashMap<>();

    @Override
    public Optional<String> findDataByKey(String key) {
        return Optional.ofNullable(data.get(Objects.requireNonNull(key, "key")));
    }

    @Override
    public void saveData(String key, String value) {
        data.put(Objects.requireNonNull(key, "key"), Objects.requireNonNull(value, "data"));
    }

    @Override
    public boolean deleteData(String key) {
        return data.remove(Objects.requireNonNull(key, "key")) != null;
    }
}
