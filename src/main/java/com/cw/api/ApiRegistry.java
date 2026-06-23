package com.cw.api;

import java.util.LinkedHashMap;
import java.util.Map;

public class ApiRegistry
{
  private final Map< String, ApiProvider > providers = new LinkedHashMap<>();

  public ApiRegistry()
  {
    providers.put("1", new WeatherApi());
    providers.put("2", new UserApi());
    providers.put("3", new MealApi());
  }

  public ApiProvider getProvider(String id)
  {
    return providers.get(id);
  }

  public void printMenu()
  {
    providers.forEach((k, v) -> System.out.println(k + ". " + v.getName()));
  }
}
