package com.cw.cli;

import com.cw.aggregator.DataAggregator;
import com.cw.api.ApiRegistry;
import com.cw.storage.DataStorage;

public interface RunMode
{
    void run(ApiRegistry registry, DataAggregator aggregator, DataStorage storage);
}
