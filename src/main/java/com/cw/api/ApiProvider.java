package com.cw.api;

import java.util.Map;

public interface ApiProvider
{
  String getName();
  String getBaseUrl();
  Map< String, String > getDefaultParams();
}
