package com.cw.polling;

import com.cw.aggregator.DataAggregator;
import com.cw.api.ApiProvider;
import com.cw.model.AggregatedData;
import com.cw.storage.DataStorage;

import java.io.IOException;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

public class PollingScheduler
{
  private final int maxConcurrent;
  private final long intervalSeconds;
  private final DataAggregator aggregator;
  private final DataStorage storage;

  private ScheduledExecutorService scheduler;
  private ExecutorService workers;
  private final AtomicBoolean running = new AtomicBoolean(false);

  public PollingScheduler(int maxConcurrent, long intervalSeconds, DataAggregator aggregator, DataStorage storage)
  {
    this.maxConcurrent = maxConcurrent;
    this.intervalSeconds = intervalSeconds;
    this.aggregator = aggregator;
    this.storage = storage;
  }

  public void start(List< ApiProvider > providers, String format, boolean append)
  {
    if (running.getAndSet(true))
    {
      System.out.println("Polling is already running.");
      return;
    }

    scheduler = Executors.newSingleThreadScheduledExecutor(runnable ->
    {
      Thread t = new Thread(runnable);
      t.setDaemon(true);
      return t;
    });

    workers = Executors.newFixedThreadPool(maxConcurrent, runnable ->
    {
      Thread t = new Thread(runnable);
      t.setDaemon(true);
      return t;
    });

    for (ApiProvider provider: providers)
    {
      submitTask(provider, format, append);
    }
  }

  public void stop()
  {
    if (!running.getAndSet(false))
    {
      return;
    }
    scheduler.shutdownNow();
    workers.shutdown();
    try
    {
      if (!workers.awaitTermination(10, TimeUnit.SECONDS))
      {
        workers.shutdownNow();
      }
    }
    catch (InterruptedException e)
    {
      workers.shutdownNow();
      Thread.currentThread().interrupt();
    }
  }

  public boolean isRunning()
  {
    return running.get();
  }

  private void submitTask(ApiProvider provider, String format, boolean append)
  {
    if (!running.get())
    {
      return;
    }
    workers.submit(() ->
    {
      try
      {
        AggregatedData result = aggregator.fetch(provider);
        storage.save(List.of(result), format, append);
        System.out.println("Fetched: " + provider.getName());
      }
      catch (IOException e)
      {
        System.err.println("Polling error [" + provider.getName() + "]: " + e.getMessage());
      }
      finally
      {
        scheduleNext(provider, format, append);
      }
    });
  }

  private void scheduleNext(ApiProvider provider, String format, boolean append)
  {
    if (!running.get())
    {
      return;
    }
    long delayMillis = intervalSeconds > 0 ? intervalSeconds * 1000 : 1;
    scheduler.schedule(() -> submitTask(provider, format, append), delayMillis, TimeUnit.MILLISECONDS);
  }
}
