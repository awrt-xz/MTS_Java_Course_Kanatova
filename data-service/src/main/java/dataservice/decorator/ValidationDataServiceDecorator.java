package dataservice.decorator;

import dataservice.api.DataService;

import java.util.Objects;
import java.util.Optional;

public final class ValidationDataServiceDecorator extends DataServiceDecorator {
    public ValidationDataServiceDecorator(DataService delegate) {
        super(delegate);
    }

    @Override
    public Optional<String> findDataByKey(String key) {
        requireNonBlank(key, "key");
        return delegate.findDataByKey(key);
    }

    @Override
    public void saveData(String key, String data) {
        requireNonBlank(key, "key");
        requireNonBlank(data, "data");
        if (data.length() > 1000) {
            throw new IllegalArgumentException("data must be at most 1000 characters");
        }
        delegate.saveData(key, data);
    }

    @Override
    public boolean deleteData(String key) {
        requireNonBlank(key, "key");
        return delegate.deleteData(key);
    }

    private static void requireNonBlank(String value, String name) {
        if (Objects.requireNonNull(value, name).isBlank()) {
            throw new IllegalArgumentException(name + " must not be blank");
        }
    }
}
