package com.cw.cli;

import com.cw.aggregator.DataAggregator;
import com.cw.api.ApiProvider;
import com.cw.api.ApiRegistry;
import com.cw.model.AggregatedData;
import com.cw.storage.DataStorage;

import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;

public abstract class BaseRunMode implements RunMode
{
  protected List< ApiProvider > resolveProviders(List< String > choices, ApiRegistry registry)
  {
    List< ApiProvider > providers = new ArrayList<>();
    for (String choice: new LinkedHashSet<>(choices))
    {
      ApiProvider provider = registry.getProvider(choice);
      if (provider != null)
      {
        providers.add(provider);
      }
    }
    return providers;
  }

  protected boolean fetchAndSave(
      List< String > choices,
      String format,
      boolean append,
      ApiRegistry registry,
      DataAggregator aggregator,
      DataStorage storage
  ) throws IOException
  {
    List< AggregatedData > results = new ArrayList<>();
    for (String choice: new LinkedHashSet<>(choices))
    {
      ApiProvider provider = registry.getProvider(choice);
      if (provider != null)
      {
        results.add(aggregator.fetch(provider));
      }
    }
    if (!results.isEmpty())
    {
      storage.save(results, format, append);
      return true;
    }
    return false;
  }
}
