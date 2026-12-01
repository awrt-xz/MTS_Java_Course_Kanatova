package dataservice;

import dataservice.api.DataService;
import dataservice.cache.CachePolicies;
import dataservice.cache.CachingDataServiceDecorator;
import dataservice.core.InMemoryDataService;
import dataservice.decorator.LoggingDataServiceDecorator;
import dataservice.decorator.MetricsDataServiceDecorator;
import dataservice.decorator.ValidationDataServiceDecorator;
import dataservice.event.DataServiceListener;
import dataservice.event.ObservableDataServiceDecorator;
import dataservice.sink.LogSink;
import dataservice.sink.MetricSink;

import java.util.function.LongSupplier;

public final class DataServiceAssembly {
    private DataServiceAssembly() {
    }

    public static DataService create(LongSupplier nanoTime, MetricSink metricSink,
                                     LogSink logSink, DataServiceListener listener) {
        DataService storage = new InMemoryDataService();
        DataService cached = new CachingDataServiceDecorator(storage, CachePolicies.presentResultsOnly());
        ObservableDataServiceDecorator observable = new ObservableDataServiceDecorator(cached);
        observable.addListener(listener);

        DataService measured = new MetricsDataServiceDecorator(observable, nanoTime, metricSink);
        DataService logged = new LoggingDataServiceDecorator(measured, logSink);
        return new ValidationDataServiceDecorator(logged);
    }
}
