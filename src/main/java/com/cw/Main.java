package com.cw;

import com.cw.aggregator.DataAggregator;
import com.cw.api.ApiRegistry;
import com.cw.cli.AutoRunMode;
import com.cw.cli.InteractiveRunMode;
import com.cw.cli.RunMode;
import com.cw.storage.DataStorage;

public class Main
{
    public static void main(String[] args)
    {
        ApiRegistry registry = new ApiRegistry();
        DataAggregator aggregator = new DataAggregator();
        DataStorage storage = new DataStorage();

        RunMode mode = (args.length >= 2) ? new AutoRunMode(args) : new InteractiveRunMode();
        mode.run(registry, aggregator, storage);
    }
}
