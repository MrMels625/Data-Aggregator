package com.cw.cli;

import com.cw.aggregator.DataAggregator;
import com.cw.api.ApiProvider;
import com.cw.api.ApiRegistry;
import com.cw.polling.PollingScheduler;
import com.cw.storage.DataStorage;

import java.util.List;
import java.util.Scanner;

public class AutoRunMode extends BaseRunMode
{
    private final String[] args;

    public AutoRunMode(String[] args)
    {
        this.args = args;
    }

    @Override
    public void run(ApiRegistry registry, DataAggregator aggregator, DataStorage storage)
    {
        AutoRunArgs parsed;
        try
        {
            parsed = AutoRunArgs.parse(args);
        }
        catch (IllegalArgumentException e)
        {
            System.err.println("Error: " + e.getMessage());
            return;
        }

        List< ApiProvider > providers = resolveProviders(parsed.choices(), registry);
        if (providers.isEmpty())
        {
            System.out.println("Auto-mode: No valid APIs selected.");
            return;
        }

        PollingScheduler pollingScheduler = new PollingScheduler(

            parsed.maxConcurrent(), parsed.intervalSeconds(), aggregator, storage
        );
        pollingScheduler.start(providers, parsed.format(), parsed.append());
        System.out.println("Auto-mode: Polling started (n = " + parsed.maxConcurrent()
            + ", t = " + parsed.intervalSeconds() + "s). Press Enter to stop.");

        new Scanner(System.in).nextLine();

        System.out.println("Stopping...");
        pollingScheduler.stop();
    }

}
