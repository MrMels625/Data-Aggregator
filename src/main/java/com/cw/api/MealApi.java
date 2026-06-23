package com.cw.api;

import java.util.Collections;
import java.util.Map;

class MealApi implements ApiProvider
{
  public String getName()
  {
    return "random meals";
  }

  public String getBaseUrl()
  {
    return "https://www.themealdb.com/api/json/v1/1/random.php";
  }

  public Map< String, String > getDefaultParams()
  {
    return Collections.emptyMap();
  }
}
