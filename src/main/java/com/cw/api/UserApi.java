package com.cw.api;

import java.util.Map;

class UserApi implements ApiProvider
{
  public String getName()
  {
    return "random users";
  }

  public String getBaseUrl()
  {
    return "https://randomuser.me/api/";
  }

  public Map<String, String> getDefaultParams()
  {
    return Map.of("results", "1");
  }
}
