package com.cw.api;

import java.util.Map;

class WeatherApi implements ApiProvider
{
  public String getName()
  {
    return "weather";
  }

  public String getBaseUrl()
  {
    return "https://api.open-meteo.com/v1/forecast";
  }

  public Map< String, String > getDefaultParams()
  {
    return Map.of("latitude", "59.930210", "longitude", "30.386394", "current_weather", "true");
  }
}
