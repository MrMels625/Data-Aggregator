package com.cw.cli;

import com.cw.aggregator.DataAggregator;
import com.cw.api.ApiProvider;
import com.cw.api.ApiRegistry;
import com.cw.polling.PollingScheduler;
import com.cw.storage.DataStorage;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.Scanner;

public class InteractiveRunMode extends BaseRunMode
{
    private PollingScheduler pollingScheduler;
    private Scanner sc;

    private record ApiInput(String input, String format) {}

    @Override
    public void run(ApiRegistry registry, DataAggregator aggregator, DataStorage storage)
    {
        sc = new Scanner(System.in);
        boolean running = true;

        while (running)
        {
            printMenu();
            String choice = sc.nextLine();

            switch (choice)
            {
                case "1" -> handleFetch(registry, aggregator, storage);
                case "2" -> handlePrint(storage);
                case "3" -> handleStartPolling(registry, aggregator, storage);
                case "4" -> handleStopPolling();
                case "0" -> running = handleExit();
                default  -> System.out.println("Incorrect input.");
            }
        }
    }

    private void printMenu()
    {
        System.out.println("1. Fetch data");
        System.out.println("2. Print data");
        System.out.println("3. Start polling");
        System.out.println("4. Stop polling");
        System.out.println("0. Exit");
        System.out.print("Choice: ");
    }

    private ApiInput readApiInput(ApiRegistry registry)
    {
        System.out.println("APIs available:");
        registry.printMenu();

        System.out.print("Enter APIs: ");
        String input = sc.nextLine();
        if (input.isEmpty())
        {
            return null;
        }

        System.out.print("Format (json/csv): ");
        String format = sc.nextLine().toLowerCase();
        if (!format.equals("json") && !format.equals("csv"))
        {
            System.err.println("Error: Invalid format.");
            return null;
        }

        return new ApiInput(input, format);
    }

    private void handleFetch(ApiRegistry registry, DataAggregator aggregator, DataStorage storage)
    {
        ApiInput apiInput = readApiInput(registry);
        if (apiInput == null)
        {
            return;
        }

        System.out.print("Mode (1: new, 2: append): ");
        boolean append = sc.nextLine().equals("2");

        try
        {
            boolean saved = fetchAndSave(
                Arrays.asList(apiInput.input().split(" ")),
                apiInput.format(),
                append,
                registry, aggregator, storage
            );
            if (saved)
            {
                System.out.println("Data stored successfully.");
            }
        }
        catch (IOException e)
        {
            System.err.println("IO Error: " + e.getMessage());
        }
        catch (IllegalArgumentException e)
        {
            System.err.println("Input format error: " + e.getMessage());
        }
    }

    private void handlePrint(DataStorage storage)
    {
        System.out.print("Format to print (json/csv): ");
        String format = sc.nextLine().toLowerCase();
        try
        {
            storage.printFile(format);
        }
        catch (IOException e)
        {
            System.err.println("IO Error: " + e.getMessage());
        }
    }

    private void handleStartPolling(ApiRegistry registry, DataAggregator aggregator, DataStorage storage)
    {
        if (pollingScheduler != null && pollingScheduler.isRunning())
        {
            System.out.println("Polling is already running.");
            return;
        }

        ApiInput apiInput = readApiInput(registry);
        if (apiInput == null)
        {
            return;
        }

        System.out.print("Mode (1: new, 2: append): ");
        boolean append = sc.nextLine().equals("2");

        int maxConcurrent = readInt("Max concurrent tasks: ");
        if (maxConcurrent < 0)
        {
            return;
        }

        long intervalSeconds = readLong("Polling interval (in seconds): ");
        if (intervalSeconds < 0)
        {
            return;
        }

        List< ApiProvider > providers = resolveProviders(Arrays.asList(apiInput.input().split(" ")), registry);
        if (providers.isEmpty())
        {
            System.out.println("No valid APIs selected.");
            return;
        }

        pollingScheduler = new PollingScheduler(maxConcurrent, intervalSeconds, aggregator, storage);
        pollingScheduler.start(providers, apiInput.format(), append);
        System.out.println("Polling started (n = " + maxConcurrent + ", t = " + intervalSeconds + "s).");
    }

    private void handleStopPolling()
    {
        if (pollingScheduler == null || !pollingScheduler.isRunning())
        {
            System.out.println("Polling is not running.");
            return;
        }
        pollingScheduler.stop();
        System.out.println("Polling stopped.");
    }

    private boolean handleExit()
    {
        if (pollingScheduler != null && pollingScheduler.isRunning())
        {
            pollingScheduler.stop();
        }
        return false;
    }

    @SuppressWarnings("SameParameterValue")
    private int readInt(String prompt)
    {
        System.out.print(prompt);
        try
        {
            int value = Integer.parseInt(sc.nextLine().trim());
            if (value < 1)
            {
                System.err.println("Value must be >= 1.");
                return -1;
            }
            return value;
        }
        catch (NumberFormatException e)
        {
            System.err.println("Invalid integer value.");
            return -1;
        }
    }

    @SuppressWarnings("SameParameterValue")
    private long readLong(String prompt)
    {
        System.out.print(prompt);
        try
        {
            long value = Long.parseLong(sc.nextLine().trim());
            if (value < 0)
            {
                System.err.println("Value must be >= 0.");
                return -1;
            }
            return value;
        }
        catch (NumberFormatException e)
        {
            System.err.println("Invalid long value.");
            return -1;
        }
    }
}
